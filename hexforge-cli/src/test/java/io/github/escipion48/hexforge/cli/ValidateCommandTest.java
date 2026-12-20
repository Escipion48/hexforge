package io.github.escipion48.hexforge.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ValidateCommandTest {

    private static final Path EXAMPLES = Path.of("..", "examples");

    private final StringWriter out = new StringWriter();
    private final StringWriter err = new StringWriter();

    private int run(String... args) {
        CommandLine commandLine = HexforgeCli.commandLine();
        commandLine.setColorScheme(CommandLine.Help.defaultColorScheme(CommandLine.Help.Ansi.OFF));
        commandLine.setOut(new PrintWriter(out));
        commandLine.setErr(new PrintWriter(err));
        return commandLine.execute(args);
    }

    @Test
    void shouldReportEveryFileValidWhenReferenceModulesAreChecked() {
        int exitCode =
                run(
                        "validate",
                        EXAMPLES.resolve("users.hexforge.yaml").toString(),
                        EXAMPLES.resolve("catalog.hexforge.yaml").toString(),
                        EXAMPLES.resolve("notes.hexforge.yaml").toString());

        assertThat(exitCode).isZero();
        assertThat(out.toString().lines()).hasSize(3).allMatch(line -> line.endsWith(": valid"));
        assertThat(err.toString()).isEmpty();
    }

    @Test
    void shouldPrintDiagnosticsAndExitWithOneWhenModuleIsInvalid(@TempDir Path project)
            throws IOException {
        Path settings = project.resolve(".hexforge/project.yaml");
        Files.createDirectories(settings.getParent());
        Files.writeString(settings, "basePackage: com.example\n");
        Path module = project.resolve("shop.hexforge.yaml");
        Files.writeString(
                module,
                """
                hexforge: 1
                module: shop
                valueObject:
                  Basket:
                    fields: { total: Money }
                """);

        int exitCode = run("validate", module.toString());

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString())
                .contains(
                        module
                                + ":5:15: error: field 'total': unknown type 'Money': not a scalar,"
                                + " nor a type of this module; use ext:<qualified.Name> for types"
                                + " of other modules [unknown-type]");
        assertThat(out.toString()).contains(module + ": 1 error");
    }

    @Test
    void shouldNoteMissingSettingsWhenNoProjectFileIsFound(@TempDir Path project)
            throws IOException {
        Path module = project.resolve("shop.hexforge.yaml");
        Files.writeString(module, "hexforge: 1\nmodule: shop\n");

        int exitCode = run("validate", module.toString());

        assertThat(exitCode).isZero();
        assertThat(err.toString()).contains("note: no .hexforge");
    }

    @Test
    void shouldStopWhenProjectSettingsAreInvalid(@TempDir Path project) throws IOException {
        Path settings = project.resolve(".hexforge/project.yaml");
        Files.createDirectories(settings.getParent());
        Files.writeString(settings, "java: 27\n");
        Path module = project.resolve("shop.hexforge.yaml");
        Files.writeString(module, "hexforge: 1\nmodule: shop\n");

        int exitCode = run("validate", module.toString());

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString()).contains("missing required key 'basePackage'");
        assertThat(out.toString()).contains("not checked");
    }

    @Test
    void shouldFailWhenFileDoesNotExist() {
        int exitCode = run("validate", "missing.hexforge.yaml");

        assertThat(exitCode).isEqualTo(1);
        assertThat(err.toString()).contains("missing.hexforge.yaml: error: file not found");
    }

    @Test
    void shouldRequireAtLeastOneFileWhenNoneIsGiven() {
        int exitCode = run("validate");

        assertThat(exitCode).isEqualTo(CommandLine.ExitCode.USAGE);
        assertThat(err.toString()).contains("Missing required parameter");
    }
}
