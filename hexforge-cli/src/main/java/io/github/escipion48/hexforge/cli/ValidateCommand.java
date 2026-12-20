package io.github.escipion48.hexforge.cli;

import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.dsl.ModuleLoader;
import io.github.escipion48.hexforge.dsl.ProjectSettingsLoader;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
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

    private final ModuleLoader modules = new ModuleLoader();
    private final ProjectSettingsLoader projects = new ProjectSettingsLoader();

    @Override
    public Integer call() throws IOException {
        boolean valid = true;
        for (Path file : files) {
            valid &= validate(file);
        }
        return valid ? ExitCodes.OK : ExitCodes.VALIDATION_ERRORS;
    }

    private boolean validate(Path file) throws IOException {
        PrintWriter out = spec.commandLine().getOut();
        PrintWriter err = spec.commandLine().getErr();
        if (!Files.isRegularFile(file)) {
            err.println(file + ": error: file not found");
            return false;
        }
        Optional<ProjectSettings> settings = Optional.empty();
        Optional<Path> settingsFile = ProjectSettingsLoader.find(parent(file));
        if (settingsFile.isPresent()) {
            Loaded<ProjectSettings> loaded = projects.load(relative(settingsFile.get()));
            print(err, loaded.diagnostics());
            if (loaded.hasErrors()) {
                out.println(file + ": not checked, fix " + relative(settingsFile.get()) + " first");
                return false;
            }
            settings = loaded.value();
        } else {
            err.println(
                    file
                            + ": note: no .hexforge/project.yaml found; requester types are not checked");
        }
        Loaded<ModuleModel> module = modules.load(file, settings);
        print(err, module.diagnostics());
        long errors = module.diagnostics().stream().filter(Diagnostic::isError).count();
        out.println(file + ": " + (errors == 0 ? "valid" : errors + plural(" error", errors)));
        err.flush();
        out.flush();
        return errors == 0;
    }

    private static void print(PrintWriter err, List<Diagnostic> diagnostics) {
        diagnostics.forEach(d -> err.println(d.format()));
    }

    private static Path parent(Path file) {
        Path parent = file.toAbsolutePath().getParent();
        return parent != null ? parent : file.toAbsolutePath();
    }

    /** Shows settings files relative to the working directory, like the module files given. */
    private static Path relative(Path file) {
        Path workingDirectory = Path.of("").toAbsolutePath();
        return file.startsWith(workingDirectory) ? workingDirectory.relativize(file) : file;
    }

    private static String plural(String word, long count) {
        return count == 1 ? word : word + "s";
    }
}
