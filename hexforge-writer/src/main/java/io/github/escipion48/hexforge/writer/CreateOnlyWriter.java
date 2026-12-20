package io.github.escipion48.hexforge.writer;

import io.github.escipion48.hexforge.model.GeneratedFile;
import io.github.escipion48.hexforge.model.GenerationPlan;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes a {@link GenerationPlan} without ever overwriting a file (ADR-0004), then records what it
 * wrote in the {@link Manifest}. The only part of the pipeline with side effects.
 */
public final class CreateOnlyWriter {

    public WriteResult write(Path projectRoot, GenerationPlan plan, WriteMode mode) {
        List<String> fresh = new ArrayList<>();
        List<String> existing = new ArrayList<>();
        for (GeneratedFile file : plan.files()) {
            (Files.exists(projectRoot.resolve(file.path())) ? existing : fresh).add(file.path());
        }
        if (mode == WriteMode.DRY_RUN) {
            return new WriteResult(fresh, List.of(), existing);
        }
        if (mode == WriteMode.CREATE && !existing.isEmpty()) {
            return new WriteResult(List.of(), List.of(), existing);
        }
        Map<String, String> written = new LinkedHashMap<>();
        for (GeneratedFile file : plan.files()) {
            if (fresh.contains(file.path())) {
                create(projectRoot.resolve(file.path()), file.content());
                written.put(file.path(), Manifest.sha256(file.content()));
            }
        }
        if (!written.isEmpty()) {
            Manifest.read(projectRoot).with(written).write(projectRoot);
        }
        return new WriteResult(fresh, existing, List.of());
    }

    private static void create(Path target, String content) {
        try {
            Files.createDirectories(target.getParent());
            Files.writeString(
                    target,
                    content,
                    StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE_NEW);
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot write " + target, exception);
        }
    }
}
