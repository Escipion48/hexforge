package io.github.escipion48.hexforge.dsl;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.SourceLocation;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A parsed YAML file: its JSON tree plus the source position of every key and array item, indexed
 * by JSON pointer, so diagnostics can point at lines.
 */
final class YamlDocument {

    private static final YAMLFactory FACTORY =
            YAMLFactory.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    private static final ObjectMapper MAPPER = new ObjectMapper(FACTORY);

    private final String source;
    private final JsonNode root;
    private final Map<String, SourceLocation> locations;

    private YamlDocument(String source, JsonNode root, Map<String, SourceLocation> locations) {
        this.source = source;
        this.root = root;
        this.locations = locations;
    }

    static Loaded<YamlDocument> parse(String source, String text) {
        try {
            Map<String, SourceLocation> locations = index(source, text);
            JsonNode root = MAPPER.readTree(text);
            if (root == null || root.isMissingNode() || root.isNull()) {
                return Loaded.failed(
                        List.of(
                                Diagnostic.error(
                                        "yaml-syntax",
                                        "the file is empty",
                                        SourceLocation.of(source))));
            }
            return Loaded.of(new YamlDocument(source, root, locations), List.of());
        } catch (JacksonException exception) {
            return Loaded.failed(
                    List.of(
                            Diagnostic.error(
                                    "yaml-syntax",
                                    firstLine(exception.getOriginalMessage()),
                                    location(source, exception.getLocation()))));
        } catch (IOException exception) {
            throw new IllegalStateException("reading from a string cannot fail", exception);
        }
    }

    String source() {
        return source;
    }

    JsonNode root() {
        return root;
    }

    /** Position of the key or array item at {@code pointer}, or of its closest parent. */
    SourceLocation at(String pointer) {
        String current = pointer;
        while (true) {
            SourceLocation location = locations.get(current);
            if (location != null) {
                return location;
            }
            if (current.isEmpty()) {
                return SourceLocation.of(source);
            }
            current = current.substring(0, current.lastIndexOf('/'));
        }
    }

    static String child(String pointer, String name) {
        return pointer + "/" + name.replace("~", "~0").replace("/", "~1");
    }

    static String child(String pointer, int index) {
        return pointer + "/" + index;
    }

    private static Map<String, SourceLocation> index(String source, String text)
            throws IOException {
        Map<String, SourceLocation> locations = new HashMap<>();
        Deque<Frame> stack = new ArrayDeque<>();
        try (JsonParser parser = FACTORY.createParser(text)) {
            JsonToken token;
            while ((token = parser.nextToken()) != null) {
                SourceLocation here = location(source, parser.currentTokenLocation());
                if (token == JsonToken.FIELD_NAME) {
                    Frame frame = stack.element();
                    frame.pending = child(frame.pointer, parser.currentName());
                    locations.putIfAbsent(frame.pending, here);
                    continue;
                }
                if (token == JsonToken.END_OBJECT || token == JsonToken.END_ARRAY) {
                    stack.pop();
                    continue;
                }
                String pointer;
                if (stack.isEmpty()) {
                    pointer = "";
                } else if (stack.element().array) {
                    Frame frame = stack.element();
                    pointer = child(frame.pointer, frame.index++);
                } else {
                    pointer = stack.element().pending;
                }
                locations.putIfAbsent(pointer, here);
                if (token == JsonToken.START_OBJECT || token == JsonToken.START_ARRAY) {
                    stack.push(new Frame(pointer, token == JsonToken.START_ARRAY));
                }
            }
        }
        return locations;
    }

    private static SourceLocation location(String source, JsonLocation location) {
        if (location == null || location.getLineNr() < 1) {
            return SourceLocation.of(source);
        }
        return new SourceLocation(
                source, location.getLineNr(), Math.max(location.getColumnNr(), 1));
    }

    private static String firstLine(String message) {
        String text = message == null ? "invalid YAML" : message.strip();
        int newline = text.indexOf('\n');
        return newline < 0 ? text : text.substring(0, newline).strip();
    }

    private static final class Frame {
        private final String pointer;
        private final boolean array;
        private int index;
        private String pending;

        private Frame(String pointer, boolean array) {
            this.pointer = pointer;
            this.array = array;
        }
    }
}
