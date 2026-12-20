package io.github.escipion48.hexforge.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class HexforgeCliTest {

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
    void shouldPrintNameAndProjectVersionWhenVersionIsRequested() {
        int exitCode = run("--version");

        assertThat(exitCode).isZero();
        assertThat(out.toString().strip()).isEqualTo("hexforge 0.1.0-SNAPSHOT");
    }

    @Test
    void shouldDescribeUsageWhenHelpIsRequested() {
        int exitCode = run("--help");

        assertThat(exitCode).isZero();
        assertThat(out.toString()).startsWith("Usage: hexforge");
    }

    @Test
    void shouldFailWithUsageErrorWhenOptionIsUnknown() {
        int exitCode = run("--unknown");

        assertThat(exitCode).isEqualTo(CommandLine.ExitCode.USAGE);
        assertThat(err.toString()).contains("Unknown option: '--unknown'");
    }
}
