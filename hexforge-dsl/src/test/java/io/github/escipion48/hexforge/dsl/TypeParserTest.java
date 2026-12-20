package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.escipion48.hexforge.dsl.TypeParser.ParsedType;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.CollectionKind;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TypeParserTest {

    private final TypeParser parser =
            new TypeParser(Map.of("Money", DeclaredKind.VALUE_OBJECT, "Line", DeclaredKind.ENTITY));

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(
            delimiter = '|',
            value = {
                "String | String",
                "long | long",
                "Money | Money",
                "List<Money> | List<Money>",
                "Set<long> | Set<Long>",
                "List< Set<int> > | List<Set<Integer>>",
                "ext:com.example.security.AuthenticatedUser | AuthenticatedUser",
                "Set<ext:java.time.DayOfWeek> | Set<DayOfWeek>",
                "Pageable | Pageable",
                "PagedResponse<Line> | PagedResponse<Line>",
                "SliceResponse<boolean> | SliceResponse<Boolean>"
            })
    void shouldProduceJavaNameWhenTypeIsValid(String expression, String javaName)
            throws InvalidSpecException {
        assertThat(parser.parse(expression).type().javaName()).isEqualTo(javaName);
    }

    @Test
    void shouldMarkNullableWhenTypeEndsWithQuestionMark() throws InvalidSpecException {
        ParsedType parsed = parser.parse("List<Money>?");

        assertThat(parsed.nullable()).isTrue();
        assertThat(parsed.type())
                .isEqualTo(
                        new TypeRef.Collection(
                                CollectionKind.LIST,
                                new TypeRef.Declared("Money", DeclaredKind.VALUE_OBJECT)));
    }

    @Test
    void shouldResolveScalarWhenKeywordMatches() throws InvalidSpecException {
        assertThat(parser.parse("ZonedDateTime").type())
                .isEqualTo(new TypeRef.Scalar(ScalarType.ZONED_DATE_TIME));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(
            delimiter = '|',
            value = {
                "'' | type-syntax",
                "? | type-syntax",
                "List | type-syntax",
                "List<String | type-syntax",
                "List<String>> | type-syntax",
                "List<String?> | type-syntax",
                "ext:Owner | type-syntax",
                "ext:com.example.owner | type-syntax",
                "123 | type-syntax",
                "Money Line | type-syntax",
                "string | unknown-type",
                "Map<String> | unknown-type",
                "Optional<String> | unknown-type"
            })
    void shouldRejectWithCodeWhenTypeIsInvalid(String expression, String code) {
        assertThatThrownBy(() -> parser.parse(expression))
                .isInstanceOfSatisfying(
                        InvalidSpecException.class, e -> assertThat(e.code()).isEqualTo(code));
    }
}
