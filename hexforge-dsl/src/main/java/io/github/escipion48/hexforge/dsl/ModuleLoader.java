package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import io.github.escipion48.hexforge.model.spec.ModuleSpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Reads a {@code *.hexforge.yaml} file into a resolved {@link ModuleModel}: YAML parsing, JSON
 * Schema validation, then resolution and semantic rules. Thread-safe; create once and reuse.
 */
public final class ModuleLoader {

    private final SchemaValidator schema = new SchemaValidator(SchemaValidator.MODULE_SCHEMA);

    /**
     * Loads a module file. Diagnostics name the file as given, so pass a path relative to where the
     * user works.
     */
    public Loaded<ModuleModel> load(Path file, Optional<ProjectSettings> settings)
            throws IOException {
        return load(file.toString(), Files.readString(file, StandardCharsets.UTF_8), settings);
    }

    /** Loads module text; {@code source} is the name used in diagnostics. */
    public Loaded<ModuleModel> load(
            String source, String text, Optional<ProjectSettings> settings) {
        Loaded<YamlDocument> document = YamlDocument.parse(source, text);
        if (document.value().isEmpty()) {
            return Loaded.failed(document.diagnostics());
        }
        List<Diagnostic> structural = schema.validate(document.value().get());
        if (!structural.isEmpty()) {
            return Loaded.failed(structural);
        }
        ModuleSpec spec = ModuleSpecReader.read(document.value().get());
        return ModuleResolver.resolve(spec, settings);
    }
}
