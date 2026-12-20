package io.github.escipion48.hexforge.cli;

import io.github.escipion48.hexforge.cli.ModuleInputs.Settings;
import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

/**
 * {@code hexforge validate}: checks module files and prints compiler-like diagnostics. Project
 * settings are read from the closest {@code .hexforge/project.yaml} above each file.
 */
@Command(
        name = "validate",
        mixinStandardHelpOptions = true,
        description = "Checks *.hexforge.yaml module files without generating anything.")
final class ValidateCommand implements Callable<Integer> {

    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "FILE", arity = "1..*", description = "Module files to check.")
    private List<Path> files;

    @Override
    public Integer call() throws IOException {
        PrintWriter out = spec.commandLine().getOut();
        PrintWriter err = spec.commandLine().getErr();
        ModuleInputs inputs = new ModuleInputs(err);
        boolean valid = true;
        for (Path file : files) {
            valid &= validate(file, inputs, out, err);
            out.flush();
            err.flush();
        }
        return valid ? ExitCodes.OK : ExitCodes.VALIDATION_ERRORS;
    }

    private static boolean validate(
            Path file, ModuleInputs inputs, PrintWriter out, PrintWriter err) throws IOException {
        if (!ModuleInputs.exists(file, err)) {
            return false;
        }
        Settings found = inputs.settings(file);
        if (found instanceof Settings.Invalid(Path settingsFile)) {
            out.println(file + ": not checked, fix " + settingsFile + " first");
            return false;
        }
        if (found instanceof Settings.Missing) {
            err.println(
                    file
                            + ": note: no .hexforge/project.yaml found; requester types are not checked");
        }
        Optional<ProjectSettings> settings =
                found instanceof Settings.Found(ProjectSettings projectSettings, var _)
                        ? Optional.of(projectSettings)
                        : Optional.empty();
        Loaded<ModuleModel> module = inputs.module(file, settings);
        long errors = ModuleInputs.errors(module.diagnostics());
        out.println(file + ": " + summary(errors));
        return errors == 0;
    }

    private static String summary(long errors) {
        if (errors == 0) {
            return "valid";
        }
        return errors + (errors == 1 ? " error" : " errors");
    }
}
