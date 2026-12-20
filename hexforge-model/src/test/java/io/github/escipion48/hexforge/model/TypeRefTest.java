package io.github.escipion48.hexforge.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.escipion48.hexforge.model.PrimaryAdapterModel.Access;
import io.github.escipion48.hexforge.model.TypeRef.CollectionKind;
import io.github.escipion48.hexforge.model.TypeRef.PageKind;
import org.junit.jupiter.api.Test;

class TypeRefTest {

    @Test
    void shouldBoxPrimitiveElementsWhenTypeIsGeneric() {
        TypeRef longs =
                new TypeRef.Collection(CollectionKind.SET, new TypeRef.Scalar(ScalarType.LONG));

        assertThat(longs.javaName()).isEqualTo("Set<Long>");
        assertThat(
                        new TypeRef.PageResult(PageKind.SLICE, new TypeRef.Scalar(ScalarType.INT))
                                .javaName())
                .isEqualTo("SliceResponse<Integer>");
        assertThat(new TypeRef.PageRequest().javaName()).isEqualTo("Pageable");
    }

    @Test
    void shouldUseSimpleNameWhenTypeIsExternal() {
        TypeRef.External external = new TypeRef.External("com.example.security.AuthenticatedUser");

        assertThat(external.javaName()).isEqualTo("AuthenticatedUser");
    }

    @Test
    void shouldFindScalarOnlyByExactKeyword() {
        assertThat(ScalarType.fromKeyword("ZonedDateTime")).contains(ScalarType.ZONED_DATE_TIME);
        assertThat(ScalarType.fromKeyword("string")).isEmpty();
    }

    @Test
    void shouldParseLanguageKeywordsWhenEnumsAreReadFromYaml() {
        assertThat(CrudOperation.fromKeyword("slice")).isEqualTo(CrudOperation.SLICE);
        assertThat(CrudOperation.DELETE.loadsById()).isTrue();
        assertThat(CrudOperation.LIST.loadsById()).isFalse();
        assertThat(Access.fromKeyword("owner-or-admin")).isEqualTo(Access.OWNER_OR_ADMIN);
        assertThatThrownBy(() -> Access.fromKeyword("owner"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNameGeneratedClassesWhenOperationIsAQuery() {
        OperationModel query =
                new OperationModel(
                        OperationModel.Kind.QUERY,
                        "GetUserById",
                        java.util.List.of(),
                        java.util.Optional.empty(),
                        java.util.Optional.empty(),
                        java.util.List.of());

        assertThat(query.inputClass()).isEqualTo("GetUserByIdQuery");
        assertThat(query.useCaseClass()).isEqualTo("GetUserByIdUseCase");
        assertThat(query.serviceClass()).isEqualTo("GetUserByIdService");
    }
}
