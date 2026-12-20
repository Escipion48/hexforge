package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.CrudOperation;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReferenceModulesTest {

    private static final Path EXAMPLES = Path.of("..", "examples");

    private static Optional<ProjectSettings> settings;

    @BeforeAll
    static void loadSettings() throws IOException {
        Loaded<ProjectSettings> loaded =
                new ProjectSettingsLoader().load(EXAMPLES.resolve(".hexforge/project.yaml"));
        assertThat(loaded.diagnostics()).isEmpty();
        settings = loaded.value();
    }

    private static ModuleModel load(String name) throws IOException {
        Loaded<ModuleModel> loaded =
                new ModuleLoader().load(EXAMPLES.resolve(name + ".hexforge.yaml"), settings);
        assertThat(loaded.diagnostics()).isEmpty();
        return loaded.value().orElseThrow();
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"users", "catalog", "notes"})
    void shouldValidateWithoutDiagnosticsWhenReferenceModuleIsLoaded(String name)
            throws IOException {
        assertThat(load(name).name()).isEqualTo(name);
    }

    @Test
    void shouldResolveUsersOperationsAndExceptionsWhenUsersIsLoaded() throws IOException {
        ModuleModel users = load("users");

        assertThat(users.commands())
                .extracting(OperationModel::inputClass)
                .containsExactly(
                        "CreateUserCommand",
                        "UpdateUserCommand",
                        "DeleteUserCommand",
                        "LoginCommand");
        assertThat(users.queries())
                .extracting(OperationModel::useCaseClass)
                .containsExactly("GetUserByIdUseCase");
        assertThat(users.exceptions())
                .containsExactly("UserAccessDeniedException", "InvalidCredentialsException");
        assertThat(users.aggregateRoot().orElseThrow().fields().get(2).type().javaName())
                .isEqualTo("Set<Role>");
    }

    @Test
    void shouldAddNotFoundExceptionWhenCrudLoadsById() throws IOException {
        ModuleModel catalog = load("catalog");

        assertThat(catalog.exceptions()).containsExactly("ProductNotFoundException");
        assertThat(catalog.queries().getFirst().crud()).contains(CrudOperation.READ);
        assertThat(catalog.queries().getFirst().exceptions())
                .containsExactly("ProductNotFoundException");
        assertThat(catalog.queries().get(1).returns().orElseThrow().javaName())
                .isEqualTo("PagedResponse<Product>");
    }

    @Test
    void shouldApplyDefaultsWhenKeysAreAbsent() throws IOException {
        ModuleModel notes = load("notes");

        assertThat(notes.displayName()).isEqualTo("Notes");
        assertThat(notes.secondaryPorts().getFirst().versionColumn()).isEqualTo("version");
        assertThat(notes.primaryAdapters().getFirst().endpoints().get(1).status()).isEqualTo(200);
        assertThat(notes.commands().getFirst().returns().orElseThrow().javaName())
                .isEqualTo("UUID");
        assertThat(notes.commands().get(1).returns()).isEmpty();
    }
}
