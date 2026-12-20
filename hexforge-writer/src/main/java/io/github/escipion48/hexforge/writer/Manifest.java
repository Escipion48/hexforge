package io.github.escipion48.hexforge.writer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * {@code .hexforge/manifest.json}: every generated path and the SHA-256 of what was written, so
 * later commands know which files are still untouched (ADR-0004). Sorted, no timestamps, LF line
 * endings: the same generations always give the same bytes.
 */
public record Manifest(SortedMap<String, String> files) {

    public static final Path FILE = Path.of(".hexforge", "manifest.json");
    private static final int VERSION = 1;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public Manifest {
        files = new TreeMap<>(files);
    }

    /** The manifest of {@code projectRoot}, empty when there is none yet. */
    public static Manifest read(Path projectRoot) {
        Path file = projectRoot.resolve(FILE);
        if (!Files.exists(file)) {
            return new Manifest(new TreeMap<>());
        }
        try {
            JsonNode root = MAPPER.readTree(Files.readString(file, StandardCharsets.UTF_8));
            SortedMap<String, String> files = new TreeMap<>();
            root.path("files")
                    .properties()
                    .forEach(e -> files.put(e.getKey(), e.getValue().asString()));
            return new Manifest(files);
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot read " + file, exception);
        }
    }

    /** A copy with {@code added} entries, replacing entries with the same path. */
    public Manifest with(Map<String, String> added) {
        SortedMap<String, String> merged = new TreeMap<>(files);
        merged.putAll(added);
        return new Manifest(merged);
    }

    public void write(Path projectRoot) {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("version", VERSION);
        ObjectNode entries = root.putObject("files");
        files.forEach(entries::put);
        DefaultPrettyPrinter printer =
                new DefaultPrettyPrinter().withObjectIndenter(new DefaultIndenter("  ", "\n"));
        try {
            Path file = projectRoot.resolve(FILE);
            Files.createDirectories(file.getParent());
            String json = MAPPER.writer().with(printer).writeValueAsString(root) + "\n";
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot write the manifest", exception);
        }
    }

    /** Lower-case hex SHA-256 of the UTF-8 bytes of {@code content}. */
    public static String sha256(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of()
                    .formatHex(digest.digest(content.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("every JDK has SHA-256", exception);
        }
    }
}
