package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLFactory;
import tools.jackson.dataformat.yaml.YAMLMapper;

/**
 * A parsed YAML file: its JSON tree plus the source position of every key and array item, indexed
 * by JSON pointer, so diagnostics can point at lines.
 */
final class YamlDocument {

    private static final YAMLMapper MAPPER =
            YAMLMapper.builder(
                            YAMLFactory.builder()
                                    .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                                    .build())
                    .build();

    /**
     * Streams tokens for positions; duplicate keys are reported by this class, with its own
     * message.
     */
    private static final YAMLMapper INDEXER = YAMLMapper.builder().build();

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
                                        RuleCodes.YAML_SYNTAX,
                                        "the file is empty",
                                        SourceLocation.of(source))));
            }
            return Loaded.of(new YamlDocument(source, root, locations), List.of());
        } catch (DuplicateKey duplicate) {
            return Loaded.failed(
                    List.of(
                            Diagnostic.error(
                                    RuleCodes.YAML_SYNTAX,
                                    "duplicate key '" + duplicate.name + "'",
                                    duplicate.at)));
        } catch (JacksonException exception) {
            return Loaded.failed(
                    List.of(
                            Diagnostic.error(
                                    RuleCodes.YAML_SYNTAX,
                                    firstLine(exception.getOriginalMessage()),
                                    location(source, exception.getLocation()))));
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

    private static Map<String, SourceLocation> index(String source, String text) {
        Indexer indexer = new Indexer();
        try (JsonParser parser = INDEXER.createParser(text)) {
            JsonToken token;
            while ((token = parser.nextToken()) != null) {
                SourceLocation here = location(source, parser.currentTokenLocation());
                switch (token) {
                    case PROPERTY_NAME -> indexer.key(parser.currentName(), here);
                    case END_OBJECT, END_ARRAY -> indexer.close();
                    default -> indexer.value(token, here);
                }
            }
        }
        return indexer.locations;
    }

    /** Tracks the JSON pointer of every token while the YAML streams by. */
    private static final class Indexer {
        private final Map<String, SourceLocation> locations = new HashMap<>();
        private final Deque<Frame> stack = new ArrayDeque<>();

        void key(String name, SourceLocation here) {
            Frame frame = stack.element();
            if (!frame.names.add(name)) {
                throw new DuplicateKey(name, here);
            }
            frame.pending = child(frame.pointer, name);
            locations.putIfAbsent(frame.pending, here);
        }

        void close() {
            stack.pop();
        }

        void value(JsonToken token, SourceLocation here) {
            String pointer = currentPointer();
            locations.putIfAbsent(pointer, here);
            if (token == JsonToken.START_OBJECT || token == JsonToken.START_ARRAY) {
                stack.push(new Frame(pointer, token == JsonToken.START_ARRAY));
            }
        }

        /** Pointer of the value being read: the root, the next array item or the pending key. */
        private String currentPointer() {
            if (stack.isEmpty()) {
                return "";
            }
            Frame frame = stack.element();
            return frame.array ? child(frame.pointer, frame.index++) : frame.pending;
        }
    }

    private static SourceLocation location(String source, TokenStreamLocation location) {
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
        private final Set<String> names = new HashSet<>();
        private int index;
        private String pending;

        private Frame(String pointer, boolean array) {
            this.pointer = pointer;
            this.array = array;
        }
    }

    /** A key repeated in the same mapping; YAML would silently keep the last one. */
    private static final class DuplicateKey extends RuntimeException {
        @java.io.Serial private static final long serialVersionUID = 1L;

        private final String name;
        private final transient SourceLocation at;

        private DuplicateKey(String name, SourceLocation at) {
            super(name, null, false, false);
            this.name = name;
            this.at = at;
        }
    }
}
