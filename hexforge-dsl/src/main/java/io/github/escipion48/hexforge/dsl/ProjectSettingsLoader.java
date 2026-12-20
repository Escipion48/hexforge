package io.github.escipion48.hexforge.dsl;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** Finds and reads {@code .hexforge/project.yaml}. */
public final class ProjectSettingsLoader {

    /** Location of the settings file relative to the project root. */
    public static final Path SETTINGS_FILE = Path.of(".hexforge", "project.yaml");

    private final SchemaValidator schema = new SchemaValidator(SchemaValidator.PROJECT_SCHEMA);

    /**
     * Looks for {@code .hexforge/project.yaml} in {@code directory} and its parents.
     *
     * @return the settings file, if any
     */
    public static Optional<Path> find(Path directory) {
        for (Path current = directory.toAbsolutePath().normalize();
                current != null;
                current = current.getParent()) {
            Path candidate = current.resolve(SETTINGS_FILE);
            if (Files.isRegularFile(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    public Loaded<ProjectSettings> load(Path file) throws IOException {
        return load(file.toString(), Files.readString(file, StandardCharsets.UTF_8));
    }

    /** Loads settings text; {@code source} is the name used in diagnostics. */
    public Loaded<ProjectSettings> load(String source, String text) {
        Loaded<YamlDocument> document = YamlDocument.parse(source, text);
        if (document.value().isEmpty()) {
            return Loaded.failed(document.diagnostics());
        }
        List<Diagnostic> structural = schema.validate(document.value().get());
        if (!structural.isEmpty()) {
            return Loaded.failed(structural);
        }
        JsonNode root = document.value().get().root();
        JsonNode principal = root.get("securityPrincipal");
        return Loaded.of(
                new ProjectSettings(
                        root.path("basePackage").asText(),
                        root.path("java").asInt(ProjectSettings.DEFAULT_JAVA_VERSION),
                        Optional.ofNullable(principal).map(JsonNode::asText),
                        root.path("lombok").asBoolean(false)),
                List.of());
    }
}
