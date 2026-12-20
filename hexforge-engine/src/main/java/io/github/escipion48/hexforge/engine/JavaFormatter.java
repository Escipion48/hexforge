package io.github.escipion48.hexforge.engine;

import com.google.googlejavaformat.java.Formatter;
import com.google.googlejavaformat.java.FormatterException;
import com.google.googlejavaformat.java.JavaFormatterOptions;

/**
 * Formats generated Java with google-java-format in AOSP style, removes unused imports and sorts
 * the rest. A template that produces invalid Java fails here, never in the user's project.
 */
public final class JavaFormatter {

    private final Formatter formatter =
            new Formatter(
                    JavaFormatterOptions.builder().style(JavaFormatterOptions.Style.AOSP).build());

    public String format(String path, String source) {
        try {
            return formatter.formatSourceAndFixImports(source);
        } catch (FormatterException exception) {
            throw new IllegalStateException(
                    "template produced invalid Java for "
                            + path
                            + ": "
                            + exception.getMessage()
                            + "\n"
                            + source,
                    exception);
        }
    }
}
