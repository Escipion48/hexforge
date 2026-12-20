package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.escipion48.hexforge.model.MethodModel;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SignatureParserTest {

    private final SignatureParser parser =
            new SignatureParser(new TypeParser(Map.of("Comment", DeclaredKind.ENTITY)));

    @Test
    void shouldBeVoidInstanceMethodWhenOnlyNameAndParametersAreGiven() throws InvalidSpecException {
        MethodModel method = parser.parse("changePassword(String encodedPassword)");

        assertThat(method.isStatic()).isFalse();
        assertThat(method.returnType()).isEmpty();
        assertThat(method.name()).isEqualTo("changePassword");
        assertThat(method.parameters())
                .singleElement()
                .satisfies(p -> {
                    assertThat(p.name()).isEqualTo("encodedPassword");
                    assertThat(p.type().javaName()).isEqualTo("String");
                });
    }

    @Test
    void shouldReadStaticAndReturnTypeWhenTheyPrecedeTheName() throws InvalidSpecException {
        MethodModel method =
                parser.parse(
                        "static List<Comment> recent(ext:com.example.Clock clock, int? limit)");

        assertThat(method.isStatic()).isTrue();
        assertThat(method.returnType().orElseThrow().javaName()).isEqualTo("List<Comment>");
        assertThat(method.parameters())
                .extracting(MethodModel.Parameter::name)
                .containsExactly("clock", "limit");
        assertThat(method.parameters().get(1).nullable()).isTrue();
    }

    @Test
    void shouldBeVoidWhenReturnTypeIsWrittenAsVoid() throws InvalidSpecException {
        MethodModel method = parser.parse("  static void assertCanManage(UUID userId)  ");

        assertThat(method.returnType()).isEmpty();
        assertThat(method.isStatic()).isTrue();
    }

    @Test
    void shouldHaveNoParametersWhenParenthesesAreEmpty() throws InvalidSpecException {
        MethodModel method = parser.parse("boolean isPinned()");

        assertThat(method.parameters()).isEmpty();
        assertThat(method.returnType())
                .contains(
                        new TypeRef.Scalar(io.github.escipion48.hexforge.model.ScalarType.BOOLEAN));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(
            strings = {
                "pin",
                "pin(",
                "Pin()",
                "static static pin()",
                "pin(String)",
                "pin(String a, long a)",
                "String? pin()"
            })
    void shouldRejectWhenSignatureIsMalformed(String signature) {
        assertThatThrownBy(() -> parser.parse(signature))
                .isInstanceOfSatisfying(
                        InvalidSpecException.class,
                        e ->
                                assertThat(e.code())
                                        .isIn("signature-syntax", "type-syntax", "unknown-type"));
    }
}
