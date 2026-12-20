package io.github.escipion48.hexforge.kits;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.dsl.Loaded;
import io.github.escipion48.hexforge.dsl.ModuleLoader;
import io.github.escipion48.hexforge.dsl.ProjectSettingsLoader;
import io.github.escipion48.hexforge.engine.Generator;
import io.github.escipion48.hexforge.model.GeneratedFile;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Generates every reference module of {@code examples/} and compares the plan byte for byte with
 * {@code src/test/resources/golden/<case>} (see {@link #goldenPath}). Run with {@code
 * -Dhexforge.golden.update=true} to rewrite the expected files, then review the diff
 * (docs/TESTING.md).
 */
class GoldenTest {

    private static final Path EXAMPLES = Path.of("..", "examples");
    private static final Path GOLDEN = Path.of("src", "test", "resources", "golden");
    private static final String JAVA = "src/main/java/";
    private static final String RESOURCES = "src/main/resources/";
    private static final boolean UPDATE = Boolean.getBoolean("hexforge.golden.update");

    /** Case name, module file and settings overrides. */
    private record Case(String name, String module, boolean lombok) {}

    private static final List<Case> CASES =
            List.of(
                    new Case("users", "users", false),
                    new Case("catalog", "catalog", false),
                    new Case("notes", "notes", false),
                    new Case("users-lombok", "users", true));

    private final Generator generator = Generator.withInstalledKits();

    @TestFactory
    Stream<DynamicContainer> shouldGenerateExactlyTheExpectedFilesWhenReferenceModuleIsGenerated()
            throws IOException {
        ProjectSettings base =
                new ProjectSettingsLoader()
                        .load(EXAMPLES.resolve(".hexforge/project.yaml"))
                        .value()
                        .orElseThrow();
        return CASES.stream().map(c -> container(c, base));
    }

    private DynamicContainer container(Case golden, ProjectSettings base) {
        ProjectSettings settings =
                new ProjectSettings(
                        base.basePackage(),
                        base.javaVersion(),
                        base.securityPrincipal(),
                        golden.lombok());
        Map<String, String> actual = new TreeMap<>();
        for (GeneratedFile file : generator.generate(module(golden, settings), settings).files()) {
            actual.put(goldenPath(file.path()), file.content());
        }
        Path expectedRoot = GOLDEN.resolve(golden.name());
        if (UPDATE) {
            rewrite(expectedRoot, actual);
        }
        Map<String, String> expected = read(expectedRoot);
        Stream<DynamicTest> sameFiles =
                Stream.of(
                        DynamicTest.dynamicTest(
                                "same file list",
                                () -> assertThat(actual.keySet()).isEqualTo(expected.keySet())));
        Stream<DynamicTest> sameContent =
                actual.entrySet().stream()
                        .filter(e -> expected.containsKey(e.getKey()))
                        .map(e ->
                                DynamicTest.dynamicTest(
                                        e.getKey(),
                                        () ->
                                                assertThat(e.getValue())
                                                        .isEqualTo(expected.get(e.getKey()))));
        return DynamicContainer.dynamicContainer(
                golden.name(), Stream.concat(sameFiles, sameContent));
    }

    private static ModuleModel module(Case golden, ProjectSettings settings) {
        try {
            Loaded<ModuleModel> loaded =
                    new ModuleLoader()
                            .load(
                                    EXAMPLES.resolve(golden.module() + ".hexforge.yaml"),
                                    java.util.Optional.of(settings));
            assertThat(loaded.diagnostics()).isEmpty();
            return loaded.value().orElseThrow();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Where a generated file is kept: Java sources without {@code src/main/java/}, resources under
     * {@code resources/}. Short paths keep a Windows checkout under its 260-character limit.
     */
    static String goldenPath(String path) {
        if (path.startsWith(JAVA)) {
            return path.substring(JAVA.length());
        }
        if (path.startsWith(RESOURCES)) {
            return "resources/" + path.substring(RESOURCES.length());
        }
        return path;
    }

    private static void rewrite(Path root, Map<String, String> files) {
        try {
            if (Files.exists(root)) {
                try (Stream<Path> old = Files.walk(root)) {
                    for (Path path : old.sorted(Comparator.reverseOrder()).toList()) {
                        Files.delete(path);
                    }
                }
            }
            for (Map.Entry<String, String> file : files.entrySet()) {
                Path target = root.resolve(file.getKey());
                Files.createDirectories(target.getParent());
                Files.writeString(target, file.getValue(), StandardCharsets.UTF_8);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Map<String, String> read(Path root) {
        Map<String, String> files = new TreeMap<>();
        if (!Files.exists(root)) {
            return files;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                String relative = root.relativize(path).toString().replace('\\', '/');
                files.put(relative, Files.readString(path, StandardCharsets.UTF_8));
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return files;
    }
}
