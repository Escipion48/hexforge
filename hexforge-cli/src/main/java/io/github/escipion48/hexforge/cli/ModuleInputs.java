package io.github.escipion48.hexforge.cli;

import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.dsl.ModuleLoader;
import io.github.escipion48.hexforge.dsl.ProjectSettingsLoader;
import io.github.escipion48.hexforge.engine.Generator;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads what commands work on: the closest {@code .hexforge/project.yaml} above a module file and
 * the module itself, printing every diagnostic to {@code err} as it goes.
 */
final class ModuleInputs {

    private final ModuleLoader modules = new ModuleLoader();
    private final ProjectSettingsLoader projects = new ProjectSettingsLoader();
    private final Generator generator = Generator.withInstalledKits();
    private final PrintWriter err;

    ModuleInputs(PrintWriter err) {
        this.err = err;
    }

    /** Project settings found above a module file. */
    sealed interface Settings {
        /** No settings file above the module. */
        record Missing() implements Settings {}

        /** The settings file exists but has errors, already printed. */
        record Invalid(Path file) implements Settings {}

        /**
         * Valid settings.
         *
         * @param projectRoot directory that contains {@code .hexforge/}
         */
        record Found(ProjectSettings settings, Path projectRoot) implements Settings {}
    }

    Settings settings(Path moduleFile) throws IOException {
        Optional<Path> file = ProjectSettingsLoader.find(parent(moduleFile));
        if (file.isEmpty()) {
            return new Settings.Missing();
        }
        Path shown = relative(file.get());
        Loaded<ProjectSettings> loaded = projects.load(shown);
        print(loaded.diagnostics());
        if (loaded.value().isEmpty()) {
            return new Settings.Invalid(shown);
        }
        Path projectRoot = file.get().getParent().getParent();
        return new Settings.Found(loaded.value().get(), projectRoot);
    }

    /**
     * Loads the module, runs the kit rules when the language rules pass, and prints every
     * diagnostic; the value is empty when there are errors.
     */
    Loaded<ModuleModel> module(Path moduleFile, Optional<ProjectSettings> settings)
            throws IOException {
        Loaded<ModuleModel> loaded = modules.load(moduleFile, settings);
        if (loaded.value().isPresent()) {
            List<Diagnostic> kitDiagnostics = generator.validate(loaded.value().get(), settings);
            List<Diagnostic> all = new ArrayList<>(loaded.diagnostics());
            all.addAll(kitDiagnostics);
            boolean valid = all.stream().noneMatch(Diagnostic::isError);
            loaded = new Loaded<>(valid ? loaded.value() : Optional.empty(), all);
        }
        print(loaded.diagnostics());
        return loaded;
    }

    Generator generator() {
        return generator;
    }

    /** Number of errors the last loaded module had, for summaries. */
    static long errors(List<Diagnostic> diagnostics) {
        return diagnostics.stream().filter(Diagnostic::isError).count();
    }

    static boolean exists(Path file, PrintWriter err) {
        if (Files.isRegularFile(file)) {
            return true;
        }
        err.println(file + ": error: file not found");
        return false;
    }

    private void print(List<Diagnostic> diagnostics) {
        diagnostics.forEach(d -> err.println(d.format()));
    }

    private static Path parent(Path file) {
        Path parent = file.toAbsolutePath().getParent();
        return parent != null ? parent : file.toAbsolutePath();
    }

    /** Shows files relative to the working directory, like the module files given. */
    static Path relative(Path file) {
        Path workingDirectory = Path.of("").toAbsolutePath();
        return file.startsWith(workingDirectory) ? workingDirectory.relativize(file) : file;
    }
}
