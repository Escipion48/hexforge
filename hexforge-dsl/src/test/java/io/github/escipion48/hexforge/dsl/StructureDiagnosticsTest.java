package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** YAML syntax and JSON Schema problems, reported before any semantic rule runs. */
class StructureDiagnosticsTest {

    private final ModuleLoader loader = new ModuleLoader();

    private List<Diagnostic> diagnostics(String yaml) {
        Loaded<ModuleModel> loaded = loader.load("shop.hexforge.yaml", yaml, Optional.empty());
        assertThat(loaded.value()).isEmpty();
        return loaded.diagnostics();
    }

    @Test
    void shouldReportEmptyFileWhenThereIsNoContent() {
        assertThat(diagnostics("# nothing\n"))
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo("yaml-syntax");
                    assertThat(d.format())
                            .isEqualTo(
                                    "shop.hexforge.yaml: error: the file is empty [yaml-syntax]");
                });
    }

    @Test
    void shouldReportLineWhenYamlIsMalformed() {
        assertThat(diagnostics("hexforge: 1\nmodule: [shop\n"))
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo("yaml-syntax");
                    assertThat(d.location().line()).isGreaterThanOrEqualTo(2);
                });
    }

    @Test
    void shouldReportDuplicateKeyWhenAKeyIsRepeated() {
        String yaml =
                """
                hexforge: 1
                module: shop
                command:
                  Pay: {}
                  Pay: {}
                """;

        assertThat(diagnostics(yaml))
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo("yaml-syntax");
                    assertThat(d.message()).contains("Duplicate field 'Pay'");
                    assertThat(d.location().line()).isEqualTo(5);
                });
    }

    @Test
    void shouldPointAtTheKeyWhenAKeyIsUnknown() {
        String yaml =
                """
                hexforge: 1
                module: shop
                command:
                  Pay:
                    crd: create
                """;

        assertThat(diagnostics(yaml))
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo("schema");
                    assertThat(d.message()).isEqualTo("unknown key 'crd' in command.Pay");
                    assertThat(d.location().line()).isEqualTo(5);
                    assertThat(d.location().column()).isEqualTo(5);
                });
    }

    @Test
    void shouldReportMissingKeyWhenARequiredKeyIsAbsent() {
        assertThat(diagnostics("hexforge: 1\n"))
                .singleElement()
                .satisfies(d -> assertThat(d.message()).isEqualTo("missing required key 'module'"));
    }

    @Test
    void shouldReportValueAndPathWhenAnEnumValueIsWrong() {
        String yaml =
                """
                hexforge: 1
                module: shop
                command:
                  Pay:
                    crud: read
                """;

        assertThat(diagnostics(yaml))
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.message()).startsWith("command.Pay.crud: ");
                    assertThat(d.location().line()).isEqualTo(5);
                });
    }

    @Test
    void shouldReportNameWhenATypeNameIsNotPascalCase() {
        String yaml =
                """
                hexforge: 1
                module: shop
                valueObject:
                  money:
                    fields: { amount: BigDecimal }
                """;

        assertThat(diagnostics(yaml))
                .isNotEmpty()
                .allSatisfy(d -> assertThat(d.code()).isEqualTo("schema"))
                .anySatisfy(d -> assertThat(d.message()).contains("money"));
    }

    @Test
    void shouldReportOnlyTheRecordBranchWhenAValueObjectHasNeitherFieldsNorValues() {
        String yaml =
                """
                hexforge: 1
                module: shop
                valueObject:
                  Money:
                    identity: { id: UUID }
                """;

        assertThat(diagnostics(yaml))
                .extracting(Diagnostic::message)
                .containsExactlyInAnyOrder(
                        "unknown key 'identity' in valueObject.Money",
                        "missing required key 'fields' in valueObject.Money");
    }

    @Test
    void shouldRejectVersionWhenDeclaredOnAnEntity() {
        String yaml =
                """
                hexforge: 1
                module: shop
                entity:
                  Line:
                    identity: { id: UUID }
                    version: true
                """;

        assertThat(diagnostics(yaml))
                .extracting(Diagnostic::message)
                .containsExactly("unknown key 'version' in entity.Line");
    }

    @Test
    void shouldRequireIdentityWhenAnEntityHasNone() {
        String yaml =
                """
                hexforge: 1
                module: shop
                entity:
                  Line:
                    fields: { quantity: int }
                """;

        assertThat(diagnostics(yaml))
                .extracting(Diagnostic::message)
                .containsExactly("missing required key 'identity' in entity.Line");
    }
}
