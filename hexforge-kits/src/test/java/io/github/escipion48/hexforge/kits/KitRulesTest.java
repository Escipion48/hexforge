package io.github.escipion48.hexforge.kits;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.dsl.ModuleLoader;
import io.github.escipion48.hexforge.engine.Generator;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * One module per kit rule of docs/KITS.md. The language rules pass, so each case must produce
 * exactly one diagnostic from a kit, with its code, on the expected line (line 1 is {@code
 * hexforge: 1}, line 2 is {@code module: shop}).
 */
class KitRulesTest {

    private static final Optional<ProjectSettings> SETTINGS =
            Optional.of(new ProjectSettings("com.example", 27, Optional.empty(), false));

    record Case(String name, String body, String code, int line) {
        @Override
        public String toString() {
            return code + ": " + name;
        }
    }

    static Stream<Case> invalidModules() {
        return Stream.of(
                new Case(
                        "kit nobody installed",
                        """
                        command:
                          Pay: {}
                        primaryAdapter:
                          ShopController:
                            kit: grpc
                        """,
                        "unknown-kit",
                        6),
                new Case(
                        "rest adapter without endpoints",
                        """
                        primaryAdapter:
                          ShopController:
                            kit: rest
                        """,
                        "missing-endpoints",
                        4),
                new Case(
                        "thrown exception without status",
                        """
                        command:
                          Pay: { throws: [PaymentRejected] }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "", handles: Pay, access: public }
                        """,
                        "unmapped-exception",
                        9),
                new Case(
                        "custom request leaving out a required field",
                        """
                        command:
                          Pay:
                            fields: { amount: long, note: String }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            requests:
                              PayRequest: { for: Pay, fields: [note] }
                            endpoints:
                              - { method: POST, path: "", handles: Pay, access: public }
                        """,
                        "request-field-required",
                        10),
                new Case(
                        "jpa port without table",
                        """
                        aggregateRoot:
                          Order:
                            identity: { id: UUID }
                        secondaryPort:
                          OrderPort:
                            aggregate: Order
                            kit: jpa
                        """,
                        "missing-table",
                        7));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidModules")
    void shouldReportTheKitRuleOnItsLineWhenTheAdapterBreaksIt(Case invalid) {
        Loaded<ModuleModel> loaded =
                new ModuleLoader()
                        .load(
                                "shop.hexforge.yaml",
                                "hexforge: 1\nmodule: shop\n" + invalid.body(),
                                SETTINGS);
        assertThat(loaded.diagnostics()).as("language rules").isEmpty();

        List<Diagnostic> diagnostics =
                Generator.withInstalledKits().validate(loaded.value().orElseThrow(), SETTINGS);

        assertThat(diagnostics)
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo(invalid.code());
                    assertThat(d.location().line()).isEqualTo(invalid.line());
                });
    }

    @Test
    void shouldAcceptEveryReferenceModuleWhenItsAdaptersAreChecked() throws IOException {
        for (String name : List.of("users", "catalog", "notes")) {
            Loaded<ModuleModel> loaded =
                    new ModuleLoader()
                            .load(Path.of("..", "examples", name + ".hexforge.yaml"), SETTINGS);

            assertThat(
                            Generator.withInstalledKits()
                                    .validate(loaded.value().orElseThrow(), SETTINGS))
                    .as(name)
                    .isEmpty();
        }
    }

    /** Every kit rule code is documented in KITS.md, and every documented code has a case. */
    @Test
    void shouldDocumentExactlyTheTestedKitRuleCodesWhenKitsReferenceIsRead() throws IOException {
        String kits = Files.readString(Path.of("..", "docs", "KITS.md"), StandardCharsets.UTF_8);
        String section = kits.substring(kits.indexOf("## Kit diagnostics"));
        String rules = section.substring(0, section.indexOf("\n## ", 1));
        Matcher codes = Pattern.compile("^\\| `([a-z-]+)` \\|", Pattern.MULTILINE).matcher(rules);
        Set<String> documented = new TreeSet<>();
        while (codes.find()) {
            documented.add(codes.group(1));
        }
        Set<String> tested = new TreeSet<>();
        invalidModules().map(Case::code).forEach(tested::add);

        assertThat(documented).isEqualTo(tested);
    }
}
