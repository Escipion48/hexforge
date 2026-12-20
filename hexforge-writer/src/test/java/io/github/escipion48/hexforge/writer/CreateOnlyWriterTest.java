package io.github.escipion48.hexforge.writer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.GeneratedFile;
import io.github.escipion48.hexforge.model.GenerationPlan;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CreateOnlyWriterTest {

    private static final String A = "src/main/java/com/example/A.java";
    private static final String B = "src/main/java/com/example/B.java";

    private final CreateOnlyWriter writer = new CreateOnlyWriter();

    @TempDir Path project;

    private static GenerationPlan plan(String... paths) {
        return new GenerationPlan(
                List.of(paths).stream()
                        .map(p -> new GeneratedFile(p, "class " + p.hashCode() + " {}\n", "core"))
                        .toList(),
                List.of());
    }

    private String read(String path) throws IOException {
        return Files.readString(project.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    void shouldWriteEveryFileAndTheManifestWhenNothingExists() throws IOException {
        WriteResult result = writer.write(project, plan(A, B), WriteMode.CREATE);

        assertThat(result.created()).containsExactly(A, B);
        assertThat(result.conflicts()).isEmpty();
        assertThat(read(A)).isEqualTo("class " + A.hashCode() + " {}\n");
        assertThat(read(".hexforge/manifest.json"))
                .startsWith("{\n  \"version\" : 1,\n  \"files\" : {\n")
                .contains("\"" + A + "\" : \"")
                .doesNotContain("\r");
    }

    @Test
    void shouldWriteNothingAndListConflictsWhenAFileExists() throws IOException {
        Files.createDirectories(project.resolve(B).getParent());
        Files.writeString(project.resolve(B), "mine");

        WriteResult result = writer.write(project, plan(A, B), WriteMode.CREATE);

        assertThat(result.conflicts()).containsExactly(B);
        assertThat(result.created()).isEmpty();
        assertThat(project.resolve(A)).doesNotExist();
        assertThat(read(B)).isEqualTo("mine");
        assertThat(project.resolve(".hexforge/manifest.json")).doesNotExist();
    }

    @Test
    void shouldWriteOnlyNewFilesWhenSkippingExistingOnes() throws IOException {
        Files.createDirectories(project.resolve(B).getParent());
        Files.writeString(project.resolve(B), "mine");

        WriteResult result = writer.write(project, plan(A, B), WriteMode.SKIP_EXISTING);

        assertThat(result.created()).containsExactly(A);
        assertThat(result.skipped()).containsExactly(B);
        assertThat(read(B)).isEqualTo("mine");
        assertThat(read(".hexforge/manifest.json")).contains(A).doesNotContain(B);
    }

    @Test
    void shouldTouchNothingWhenDryRunning() {
        WriteResult result = writer.write(project, plan(A, B), WriteMode.DRY_RUN);

        assertThat(result.created()).containsExactly(A, B);
        assertThat(project.resolve(A)).doesNotExist();
        assertThat(project.resolve(".hexforge")).doesNotExist();
    }

    @Test
    void shouldKeepEntriesOfEarlierGenerationsWhenTheManifestExists() throws IOException {
        writer.write(project, plan(A), WriteMode.CREATE);

        writer.write(project, plan(B), WriteMode.CREATE);

        assertThat(read(".hexforge/manifest.json")).contains(A).contains(B);
    }

    @Test
    void shouldRecordTheSha256OfEachFileWhenWriting() throws IOException {
        writer.write(project, plan(A), WriteMode.CREATE);

        assertThat(Manifest.read(project).files())
                .containsEntry(A, Manifest.sha256("class " + A.hashCode() + " {}\n"));
    }
}
