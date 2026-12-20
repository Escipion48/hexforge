package io.github.escipion48.hexforge.model;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Every file a generation would write, sorted by path so the plan is deterministic.
 *
 * @param markers places left for a human, e.g. {@code // hexforge: map manually}, for the report
 */
public record GenerationPlan(List<GeneratedFile> files, List<String> markers) {

    public GenerationPlan {
        files = files.stream().sorted(Comparator.comparing(GeneratedFile::path)).toList();
        markers = List.copyOf(markers);
        Set<String> paths = new HashSet<>();
        for (GeneratedFile file : files) {
            if (!paths.add(file.path())) {
                throw new IllegalArgumentException(
                        "two generated files share the path " + file.path());
            }
        }
    }
}
