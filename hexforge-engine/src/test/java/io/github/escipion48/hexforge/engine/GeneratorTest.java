package io.github.escipion48.hexforge.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.escipion48.hexforge.engine.kit.AdapterKit;
import io.github.escipion48.hexforge.engine.kit.Direction;
import io.github.escipion48.hexforge.engine.kit.KitContext;
import io.github.escipion48.hexforge.engine.kit.KitInput;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GeneratorTest {

    private static final SourceLocation AT = new SourceLocation("shop.hexforge.yaml", 7, 3);
    private static final ProjectSettings SETTINGS =
            new ProjectSettings("com.example", 27, Optional.empty(), false);

    /** A kit that records what it was asked to do. */
    private static final class FakeKit implements AdapterKit {
        private final String id;
        private final Direction direction;
        private final List<String> generated = new ArrayList<>();

        private FakeKit(String id, Direction direction) {
            this.id = id;
            this.direction = direction;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public Direction direction() {
            return direction;
        }

        @Override
        public List<Diagnostic> validate(KitInput input) {
            return List.of(Diagnostic.warning("fake", "checked " + input.adapter().name(), AT));
        }

        @Override
        public void generate(KitContext context) {
            generated.add(context.adapter().name());
            context.generation().resource(id, "fake/" + context.adapter().name() + ".txt", "x\n");
        }
    }

    private static ModuleModel module(String kit) {
        PrimaryAdapterModel adapter =
                new PrimaryAdapterModel(
                        "ShopController",
                        kit,
                        Optional.empty(),
                        List.of(),
                        Map.of(),
                        List.of(),
                        List.of(),
                        AT);
        return new ModuleModel(
                "shop",
                "Shop",
                List.of(),
                Optional.empty(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(adapter),
                List.of());
    }

    @Test
    void shouldReportUnknownKitWithItsPositionWhenNoKitHasTheId() {
        Generator generator = new Generator(List.of(new FakeKit("rest", Direction.IN)));

        List<Diagnostic> diagnostics = generator.validate(module("grpc"), Optional.of(SETTINGS));

        assertThat(diagnostics)
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo("unknown-kit");
                    assertThat(d.message()).contains("no kit 'grpc'").contains("available: rest");
                    assertThat(d.location()).isEqualTo(AT);
                });
    }

    @Test
    void shouldRejectAKitThatBuildsTheOtherSideOfTheHexagon() {
        Generator generator = new Generator(List.of(new FakeKit("jpa", Direction.OUT)));

        assertThat(generator.validate(module("jpa"), Optional.of(SETTINGS)))
                .singleElement()
                .satisfies(d -> assertThat(d.message()).contains("builds secondaryPorts"));
    }

    @Test
    void shouldRunTheKitRulesAndGenerationWhenTheKitIsInstalled() {
        FakeKit kit = new FakeKit("rest", Direction.IN);
        Generator generator = new Generator(List.of(kit));

        assertThat(generator.validate(module("rest"), Optional.empty()))
                .extracting(Diagnostic::message)
                .containsExactly("checked ShopController");
        assertThat(generator.generate(module("rest"), SETTINGS).files())
                .anySatisfy(f -> assertThat(f.path()).isEqualTo("fake/ShopController.txt"));
        assertThat(kit.generated).containsExactly("ShopController");
    }

    @Test
    void shouldRefuseTwoKitsWithTheSameId() {
        List<AdapterKit> kits =
                List.of(new FakeKit("rest", Direction.IN), new FakeKit("rest", Direction.IN));

        assertThatThrownBy(() -> new Generator(kits))
                .hasMessageContaining("two kits share the id rest");
    }
}
