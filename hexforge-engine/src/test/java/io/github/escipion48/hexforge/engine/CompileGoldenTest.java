package io.github.escipion48.hexforge.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Compiles every golden case with {@code javac -Xlint:all -Werror} against the real jMolecules,
 * Spring Modulith, Spring and Lombok jars, plus the {@code common} types that {@code init} writes
 * and the {@code ext:} types of the reference modules ({@code src/test/resources/compile-support}).
 * A template that produces code that does not compile, or compiles with warnings, fails here.
 */
class CompileGoldenTest {

    private static final Path GOLDEN = Path.of("src", "test", "resources", "golden");
    private static final Path SUPPORT = Path.of("src", "test", "resources", "compile-support");

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"users", "catalog", "notes", "users-lombok"})
    void shouldCompileWithoutWarningsWhenGoldenCaseIsBuilt(String golden, @TempDir Path classes)
            throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<String> options =
                List.of(
                        "-Xlint:all",
                        "-Xlint:-processing",
                        "-Werror",
                        "-proc:full",
                        "--release",
                        "27",
                        "-classpath",
                        System.getProperty("java.class.path"),
                        "-d",
                        classes.toString());
        StringWriter output = new StringWriter();
        boolean compiled;
        try (StandardJavaFileManager files =
                compiler.getStandardFileManager(diagnostics, Locale.ROOT, null)) {
            List<Path> sources =
                    Stream.concat(
                                    javaFiles(GOLDEN.resolve(golden).resolve("expected")),
                                    javaFiles(SUPPORT))
                            .toList();
            compiled =
                    compiler.getTask(
                                    output,
                                    files,
                                    diagnostics,
                                    options,
                                    null,
                                    files.getJavaFileObjectsFromPaths(sources))
                            .call();
        }

        assertThat(diagnostics.getDiagnostics().stream().map(CompileGoldenTest::describe))
                .as("javac diagnostics")
                .isEmpty();
        assertThat(compiled).as(output.toString()).isTrue();
    }

    private static String describe(Diagnostic<? extends JavaFileObject> diagnostic) {
        String source = diagnostic.getSource() == null ? "" : diagnostic.getSource().getName();
        return source
                + ":"
                + diagnostic.getLineNumber()
                + ": "
                + diagnostic.getKind()
                + ": "
                + diagnostic.getMessage(Locale.ROOT);
    }

    private static Stream<Path> javaFiles(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(p -> p.toString().endsWith(".java")).sorted().toList().stream();
        }
    }
}
