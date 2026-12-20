package io.github.escipion48.hexforge.model;

import java.util.Objects;

/**
 * One file of a generation plan.
 *
 * @param path relative to the project root, with forward slashes
 * @param content final text, formatted
 * @param origin what produced it, e.g. {@code core} or a kit id, for the report
 */
public record GeneratedFile(String path, String content, String origin) {

    public GeneratedFile {
        Objects.requireNonNull(path, "path should not be null");
        Objects.requireNonNull(content, "content should not be null");
        Objects.requireNonNull(origin, "origin should not be null");
        if (path.isBlank() || path.startsWith("/") || path.contains("\\") || path.contains("..")) {
            throw new IllegalArgumentException(
                    "path should be relative with forward slashes: " + path);
        }
    }
}
