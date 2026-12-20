package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProjectSettingsLoaderTest {

    private final ProjectSettingsLoader loader = new ProjectSettingsLoader();

    @Test
    void shouldApplyDefaultsWhenOnlyBasePackageIsGiven() {
        Loaded<ProjectSettings> loaded = loader.load("project.yaml", "basePackage: com.example\n");

        assertThat(loaded.value())
                .contains(new ProjectSettings("com.example", 27, Optional.empty(), false));
    }

    @Test
    void shouldEnableLombokWhenSettingsAskForIt() {
        Loaded<ProjectSettings> loaded =
                loader.load("project.yaml", "basePackage: com.example\nlombok: true\n");

        assertThat(loaded.value().orElseThrow().lombok()).isTrue();
    }

    @Test
    void shouldReportUnknownKeyWhenSettingsHaveATypo() {
        Loaded<ProjectSettings> loaded =
                loader.load("project.yaml", "basePackage: com.example\nbasepackage: x\n");

        assertThat(loaded.value()).isEmpty();
        assertThat(loaded.diagnostics())
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.message()).isEqualTo("unknown key 'basepackage'");
                    assertThat(d.location().line()).isEqualTo(2);
                });
    }

    @Test
    void shouldRejectPrincipalWhenItIsNotQualified() {
        Loaded<ProjectSettings> loaded =
                loader.load("project.yaml", "basePackage: com.example\nsecurityPrincipal: User\n");

        assertThat(loaded.diagnostics()).singleElement().extracting("code").isEqualTo("schema");
    }

    @Test
    void shouldFindSettingsInAParentDirectoryWhenSearchingFromAModuleFolder(@TempDir Path root)
            throws IOException {
        Path settings = root.resolve(".hexforge/project.yaml");
        Files.createDirectories(settings.getParent());
        Files.writeString(settings, "basePackage: com.example\n");
        Path modules = Files.createDirectories(root.resolve("docs/modules"));

        assertThat(ProjectSettingsLoader.find(modules)).contains(settings.toAbsolutePath());
    }

    @Test
    void shouldFindNothingWhenNoAncestorHasSettings(@TempDir Path root) {
        assertThat(ProjectSettingsLoader.find(root)).isEmpty();
    }
}
