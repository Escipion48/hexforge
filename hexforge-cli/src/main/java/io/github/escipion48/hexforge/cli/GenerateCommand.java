package io.github.escipion48.hexforge.cli;

import io.github.escipion48.hexforge.cli.ModuleInputs.Settings;
import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.engine.CoreGenerator;
import io.github.escipion48.hexforge.model.GenerationPlan;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.writer.CreateOnlyWriter;
import io.github.escipion48.hexforge.writer.WriteMode;
import io.github.escipion48.hexforge.writer.WriteResult;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

/**
 * {@code hexforge generate}: validates a module, generates its files and writes them into the
 * project that contains the closest {@code .hexforge/project.yaml}, never overwriting a file.
 */
@Command(
        name = "generate",
        mixinStandardHelpOptions = true,
        description = "Generates the files of a *.hexforge.yaml module (never overwrites).")
final class GenerateCommand implements Callable<Integer> {

    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "FILE", description = "Module file to generate.")
    private Path file;

    @Option(names = "--dry-run", description = "Print what would be written; write nothing.")
    private boolean dryRun;

    @Option(names = "--skip-existing", description = "Write only the files that do not exist yet.")
    private boolean skipExisting;

    private final CoreGenerator generator = new CoreGenerator();
    private final CreateOnlyWriter writer = new CreateOnlyWriter();

    @Override
    public Integer call() throws IOException {
        PrintWriter out = spec.commandLine().getOut();
        PrintWriter err = spec.commandLine().getErr();
        try {
            return generate(out, err);
        } finally {
            out.flush();
            err.flush();
        }
    }

    private int generate(PrintWriter out, PrintWriter err) throws IOException {
        if (!ModuleInputs.exists(file, err)) {
            return ExitCodes.VALIDATION_ERRORS;
        }
        ModuleInputs inputs = new ModuleInputs(err);
        Settings found = inputs.settings(file);
        if (!(found instanceof Settings.Found(var settings, Path projectRoot))) {
            if (found instanceof Settings.Missing) {
                err.println(
                        file
                                + ": error: no .hexforge/project.yaml found above it; generate"
                                + " needs at least 'basePackage' (written by hexforge init)");
            }
            return ExitCodes.VALIDATION_ERRORS;
        }
        Loaded<ModuleModel> module = inputs.module(file, Optional.of(settings));
        if (module.value().isEmpty()) {
            return ExitCodes.VALIDATION_ERRORS;
        }
        GenerationPlan plan = generator.generate(module.value().get(), settings);
        WriteResult result = writer.write(projectRoot, plan, mode());
        return report(out, err, module.value().get(), plan, result, projectRoot);
    }

    private WriteMode mode() {
        if (dryRun) {
            return WriteMode.DRY_RUN;
        }
        return skipExisting ? WriteMode.SKIP_EXISTING : WriteMode.CREATE;
    }

    private int report(
            PrintWriter out,
            PrintWriter err,
            ModuleModel module,
            GenerationPlan plan,
            WriteResult result,
            Path projectRoot) {
        Path root = ModuleInputs.relative(projectRoot.toAbsolutePath().normalize());
        String where = root.toString().isEmpty() ? "." : root.toString();
        if (result.hasConflicts() && !dryRun) {
            err.println("Nothing written: these files already exist in " + where + ":");
            list(err, result.conflicts());
            err.println("Remove them, or use --skip-existing to write only the new files.");
            return ExitCodes.WRITE_CONFLICTS;
        }
        String verb = dryRun ? "Would generate" : "Generated";
        out.println(
                verb
                        + " "
                        + count(result.created().size(), "file")
                        + " for module "
                        + module.name()
                        + " in "
                        + where
                        + ":");
        list(out, result.created());
        if (!result.skipped().isEmpty()) {
            out.println("Skipped " + count(result.skipped().size(), "existing file") + ":");
            list(out, result.skipped());
        }
        if (dryRun && result.hasConflicts()) {
            out.println("Already exist (generate would stop unless --skip-existing):");
            list(out, result.conflicts());
        }
        if (!plan.markers().isEmpty()) {
            out.println("Left for you:");
            list(out, plan.markers());
        }
        if (!dryRun) {
            out.println(
                    "Next: write the business rules with TDD where the code says"
                            + " \"hexforge: implement with TDD\".");
        }
        return ExitCodes.OK;
    }

    private static void list(PrintWriter writer, List<String> lines) {
        lines.forEach(line -> writer.println("  " + line));
    }

    private static String count(int count, String noun) {
        return count + " " + noun + (count == 1 ? "" : "s");
    }
}
