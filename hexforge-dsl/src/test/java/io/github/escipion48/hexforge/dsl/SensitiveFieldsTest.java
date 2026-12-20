package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** {@code sensitive: true} marks values that generated code must never print. */
class SensitiveFieldsTest {

    private final ModuleLoader loader = new ModuleLoader();

    @Test
    void shouldMarkFieldSensitiveWhenDeclaredSo() {
        String yaml =
                """
                hexforge: 1
                module: shop
                command:
                  Login:
                    fields:
                      username: { type: String, notBlank: true }
                      password: { type: String, notBlank: true, sensitive: true }
                """;

        ModuleModel module =
                loader.load("shop.hexforge.yaml", yaml, Optional.empty()).value().orElseThrow();

        assertThat(module.commands().getFirst().fields())
                .extracting(FieldModel::name, FieldModel::sensitive)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("username", false),
                        org.assertj.core.groups.Tuple.tuple("password", true));
    }

    @Test
    void shouldRejectSensitiveWhenItIsNotABoolean() {
        String yaml =
                """
                hexforge: 1
                module: shop
                command:
                  Login:
                    fields:
                      password: { type: String, sensitive: yes please }
                """;

        Loaded<ModuleModel> loaded = loader.load("shop.hexforge.yaml", yaml, Optional.empty());

        assertThat(loaded.diagnostics())
                .singleElement()
                .satisfies(d -> assertThat(d.code()).isEqualTo("schema"));
    }
}
