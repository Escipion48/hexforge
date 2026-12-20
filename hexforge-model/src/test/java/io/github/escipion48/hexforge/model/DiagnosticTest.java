package io.github.escipion48.hexforge.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class DiagnosticTest {

    @Test
    void shouldFormatLikeACompilerWhenLocationHasALine() {
        Diagnostic diagnostic =
                Diagnostic.error(
                        "unknown-type",
                        "unknown type 'Money'",
                        new SourceLocation("a.yaml", 5, 15));

        assertThat(diagnostic.format())
                .isEqualTo("a.yaml:5:15: error: unknown type 'Money' [unknown-type]");
    }

    @Test
    void shouldOmitPositionWhenLineIsUnknown() {
        Diagnostic diagnostic = Diagnostic.warning("note", "empty", SourceLocation.of("a.yaml"));

        assertThat(diagnostic.format()).isEqualTo("a.yaml: warning: empty [note]");
        assertThat(diagnostic.isError()).isFalse();
    }

    @Test
    void shouldSortByFileLineAndColumnWhenOrderedByPosition() {
        Diagnostic late = Diagnostic.error("b", "m", new SourceLocation("a.yaml", 9, 1));
        Diagnostic early = Diagnostic.error("b", "m", new SourceLocation("a.yaml", 2, 7));
        Diagnostic other = Diagnostic.error("a", "m", new SourceLocation("b.yaml", 1, 1));

        assertThat(List.of(other, late, early).stream().sorted(Diagnostic.BY_POSITION))
                .containsExactly(early, late, other);
    }

    @Test
    void shouldRejectNegativeLineWhenLocationIsCreated() {
        assertThatThrownBy(() -> new SourceLocation("a.yaml", -1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
