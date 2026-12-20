package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.kit.AdapterKit;
import io.github.escipion48.hexforge.engine.kit.Direction;
import io.github.escipion48.hexforge.engine.kit.KitContext;
import io.github.escipion48.hexforge.engine.kit.KitInput;
import io.github.escipion48.hexforge.model.AdapterModel;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.GenerationPlan;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.stream.Stream;

/**
 * Generates a module: domain and application by the core (GENERATED_CODE.md), infrastructure by the
 * kits of its adapters (KITS.md). Pure: the same module, settings and kits always give the same
 * plan. Reusable and thread-safe.
 */
public final class Generator {

    static final String CORE = "core";

    private final Templates templates = Templates.core();
    private final JavaFormatter formatter = new JavaFormatter();
    private final Map<String, AdapterKit> kits = new LinkedHashMap<>();

    public Generator(List<AdapterKit> kits) {
        for (AdapterKit kit : kits) {
            if (this.kits.putIfAbsent(kit.id(), kit) != null) {
                throw new IllegalArgumentException("two kits share the id " + kit.id());
            }
        }
    }

    /** A generator with every kit on the class path ({@code META-INF/services}). */
    public static Generator withInstalledKits() {
        List<AdapterKit> found = new ArrayList<>();
        ServiceLoader.load(AdapterKit.class, Generator.class.getClassLoader()).forEach(found::add);
        return new Generator(found);
    }

    /** Ids of the available kits, in discovery order. */
    public List<String> kitIds() {
        return List.copyOf(kits.keySet());
    }

    /**
     * Kit rules of every adapter: an unknown or misplaced kit, then the kit's own rules. The
     * language rules have already run (hexforge-dsl).
     */
    public List<Diagnostic> validate(ModuleModel module, Optional<ProjectSettings> settings) {
        List<Diagnostic> diagnostics = new ArrayList<>();
        for (AdapterModel adapter : adapters(module)) {
            String id = adapter.kitId().orElseThrow();
            AdapterKit kit = kits.get(id);
            Direction expected =
                    adapter instanceof io.github.escipion48.hexforge.model.PrimaryAdapterModel
                            ? Direction.IN
                            : Direction.OUT;
            if (kit == null) {
                diagnostics.add(
                        Diagnostic.error(
                                "unknown-kit",
                                "'"
                                        + adapter.name()
                                        + "': no kit '"
                                        + id
                                        + "' is installed"
                                        + (kits.isEmpty()
                                                ? ""
                                                : " (available: "
                                                        + String.join(", ", kits.keySet())
                                                        + ")"),
                                adapter.at()));
            } else if (kit.direction() != expected) {
                diagnostics.add(
                        Diagnostic.error(
                                "unknown-kit",
                                "'"
                                        + adapter.name()
                                        + "': kit '"
                                        + id
                                        + "' builds "
                                        + (kit.direction() == Direction.IN
                                                ? "primaryAdapters"
                                                : "secondaryPorts"),
                                adapter.at()));
            } else {
                diagnostics.addAll(kit.validate(new KitInput(module, settings, adapter)));
            }
        }
        return List.copyOf(diagnostics);
    }

    /** The plan of a module whose language and kit rules passed. */
    public GenerationPlan generate(ModuleModel module, ProjectSettings settings) {
        GenerationContext context = new GenerationContext(module, settings, templates, formatter);
        new DomainGenerator(context).generate();
        new ApplicationGenerator(context).generate();
        for (AdapterModel adapter : adapters(module)) {
            AdapterKit kit = kits.get(adapter.kitId().orElseThrow());
            if (kit == null) {
                throw new IllegalStateException(
                        "validate the module before generating it: no kit for " + adapter.name());
            }
            kit.generate(new KitContext(context, adapter));
        }
        return context.plan();
    }

    /** Adapters built by a kit: primary adapters, then secondary ports with a {@code kit}. */
    private static List<AdapterModel> adapters(ModuleModel module) {
        return Stream.concat(
                        module.primaryAdapters().stream().map(AdapterModel.class::cast),
                        module.secondaryPorts().stream()
                                .filter(p -> p.kit().isPresent())
                                .map(AdapterModel.class::cast))
                .toList();
    }
}
