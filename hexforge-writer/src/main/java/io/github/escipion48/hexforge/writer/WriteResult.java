package io.github.escipion48.hexforge.writer;

import java.util.List;

/**
 * What a write did (or, in a dry run, would do). Paths are relative to the project root.
 *
 * @param created files written (or to be written)
 * @param skipped existing files left untouched with {@link WriteMode#SKIP_EXISTING}
 * @param conflicts existing files that stopped a {@link WriteMode#CREATE} write
 */
public record WriteResult(List<String> created, List<String> skipped, List<String> conflicts) {

    public WriteResult {
        created = List.copyOf(created);
        skipped = List.copyOf(skipped);
        conflicts = List.copyOf(conflicts);
    }

    public boolean hasConflicts() {
        return !conflicts.isEmpty();
    }
}
