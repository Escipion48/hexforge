package io.github.escipion48.hexforge.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class GenerateCommandTest {

    private static final String SHOP =
            """
            hexforge: 1
            module: shop
            valueObject:
              Money:
                fields: { amount: long }
            command:
              Pay:
                fields: { amount: Money }
                throws: [PaymentRejected]
            """;
    private static final String MONEY = "src/main/java/com/example/shop/domain/Money.java";

    private final StringWriter out = new StringWriter();
    private final StringWriter err = new StringWriter();

    @TempDir Path project;
    private Path module;

    @BeforeEach
    void createProject() throws IOException {
        Files.createDirectories(project.resolve(".hexforge"));
        Files.writeString(project.resolve(".hexforge/project.yaml"), "basePackage: com.example\n");
        module = project.resolve("shop.hexforge.yaml");
        Files.writeString(module, SHOP);
    }

    private int run(String... args) {
        CommandLine commandLine = HexforgeCli.commandLine();
        commandLine.setColorScheme(CommandLine.Help.defaultColorScheme(CommandLine.Help.Ansi.OFF));
        commandLine.setOut(new PrintWriter(out));
        commandLine.setErr(new PrintWriter(err));
        return commandLine.execute(args);
    }

    @Test
    void shouldWriteTheModuleAndTheManifestWhenTheProjectIsEmpty() {
        int exitCode = run("generate", module.toString());

        assertThat(exitCode).isZero();
        assertThat(project.resolve(MONEY)).exists();
        assertThat(project.resolve(".hexforge/manifest.json")).exists();
        assertThat(out.toString())
                .contains("Generated 9 files for module shop")
                .contains(MONEY)
                .contains("hexforge: implement with TDD");
    }

    @Test
    void shouldStopWithExitTwoWhenFilesAlreadyExist() {
        run("generate", module.toString());

        int exitCode = run("generate", module.toString());

        assertThat(exitCode).isEqualTo(2);
        assertThat(err.toString())
                .contains("Nothing written: these files already exist")
                .contains("--skip-existing");
    }

    @Test
    void shouldWriteNothingWhenDryRunning() {
        int exitCode = run("generate", "--dry-run", module.toString());

        assertThat(exitCode).isZero();
        assertThat(out.toString()).contains("Would generate 9 files");
        assertThat(project.resolve("src")).doesNotExist();
    }

    @Test
    void shouldWriteOnlyMissingFilesWhenSkippingExistingOnes() throws IOException {
        run("generate", module.toString());
        Files.delete(project.resolve(MONEY));

        int exitCode = run("generate", "--skip-existing", module.toString());

        assertThat(exitCode).isZero();
        assertThat(out.toString())
                .contains("Generated 1 file for module shop")
                .contains("Skipped 8");
        assertThat(project.resolve(MONEY)).exists();
    }

    @Test
    void shouldRequireProjectSettingsWhenNoneAreFound(@TempDir Path elsewhere) throws IOException {
        Path lonely = elsewhere.resolve("shop.hexforge.yaml");
        Files.writeString(lonely, SHOP);

        int exitCode = run("generate", lonely.toString());

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString()).contains("no .hexforge/project.yaml found above it");
    }

    @Test
    void shouldPrintDiagnosticsAndWriteNothingWhenTheModuleIsInvalid() throws IOException {
        Files.writeString(module, SHOP.replace("amount: Money", "amount: Euro"));

        int exitCode = run("generate", module.toString());

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString()).contains("[unknown-type]");
        assertThat(project.resolve("src")).doesNotExist();
    }

    @Test
    void shouldStopWhenTheModuleFileDoesNotExist() {
        int exitCode = run("generate", project.resolve("missing.hexforge.yaml").toString());

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString()).contains("file not found");
    }
}
