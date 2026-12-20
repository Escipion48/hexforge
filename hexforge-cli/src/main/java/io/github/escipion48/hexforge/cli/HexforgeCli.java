package io.github.escipion48.hexforge.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Entry point of the {@code hexforge} command. Subcommands are added milestone by milestone (see
 * ROADMAP).
 */
@Command(
        name = "hexforge",
        mixinStandardHelpOptions = true,
        versionProvider = ProjectVersionProvider.class,
        subcommands = {ValidateCommand.class, GenerateCommand.class},
        description = "Generates hexagonal modular-monolith module skeletons for Spring Boot.")
public final class HexforgeCli implements Runnable {

    @CommandLine.Spec private CommandLine.Model.CommandSpec spec;

    public static void main(String[] args) {
        System.exit(commandLine().execute(args));
    }

    static CommandLine commandLine() {
        CommandLine commandLine = new CommandLine(new HexforgeCli());
        commandLine.setExecutionExceptionHandler((exception, failed, parseResult) -> {
            failed.getErr().println("hexforge: internal error: " + exception);
            return ExitCodes.INTERNAL_ERROR;
        });
        return commandLine;
    }

    @Override
    public void run() {
        spec.commandLine().usage(spec.commandLine().getOut());
    }
}
