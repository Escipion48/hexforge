package io.github.escipion48.hexforge.dsl;

import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import com.networknt.schema.path.NodePath;
import io.github.escipion48.hexforge.model.Diagnostic;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Checks a {@link YamlDocument} against one of the JSON Schemas shipped in {@code schema/}. */
final class SchemaValidator {

    static final String MODULE_SCHEMA = "/schema/hexforge-module.schema.json";
    static final String PROJECT_SCHEMA = "/schema/hexforge-project.schema.json";

    private static final Pattern PATH_PREFIX = Pattern.compile("^\\$[^:\\s]*:\\s*");

    private final Schema schema;

    SchemaValidator(String resource) {
        this.schema = load(resource);
    }

    List<Diagnostic> validate(YamlDocument document) {
        List<Diagnostic> diagnostics = new ArrayList<>();
        for (Error error : schema.validate(document.root())) {
            diagnostics.add(toDiagnostic(document, error));
        }
        return diagnostics;
    }

    private static Diagnostic toDiagnostic(YamlDocument document, Error error) {
        String pointer = pointer(error.getInstanceLocation());
        String where = dotted(error.getInstanceLocation());
        String property = error.getProperty();
        String message =
                switch (error.getKeyword()) {
                    case "additionalProperties" -> {
                        pointer = YamlDocument.child(pointer, property);
                        yield "unknown key '" + property + "'" + in(where);
                    }
                    case "required" -> "missing required key '" + property + "'" + in(where);
                    default ->
                            (where.isEmpty() ? "" : where + ": ")
                                    + PATH_PREFIX.matcher(error.getMessage()).replaceFirst("");
                };
        return Diagnostic.error(RuleCodes.SCHEMA, message, document.at(pointer));
    }

    private static String in(String where) {
        return where.isEmpty() ? "" : " in " + where;
    }

    private static String pointer(NodePath path) {
        String pointer = "";
        for (int i = 0; i < path.getNameCount(); i++) {
            Object element = path.getElement(i);
            pointer =
                    element instanceof Integer index
                            ? YamlDocument.child(pointer, index)
                            : YamlDocument.child(pointer, String.valueOf(element));
        }
        return pointer;
    }

    private static String dotted(NodePath path) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < path.getNameCount(); i++) {
            Object element = path.getElement(i);
            if (element instanceof Integer index) {
                text.append('[').append(index).append(']');
            } else {
                if (!text.isEmpty()) {
                    text.append('.');
                }
                text.append(element);
            }
        }
        return text.toString();
    }

    private static Schema load(String resource) {
        try (InputStream input = SchemaValidator.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException(resource + " is missing from the classpath");
            }
            return SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema(input, InputFormat.JSON);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
