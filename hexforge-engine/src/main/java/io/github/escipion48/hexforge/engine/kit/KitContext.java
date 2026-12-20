package io.github.escipion48.hexforge.engine.kit;

import io.github.escipion48.hexforge.engine.GenerationContext;
import io.github.escipion48.hexforge.model.AdapterModel;
import java.util.Objects;

/**
 * What a kit generates with: the shared generation (module, settings, packages, imports, writing)
 * and the adapter it builds.
 */
public record KitContext(GenerationContext generation, AdapterModel adapter) {

    public KitContext {
        Objects.requireNonNull(generation, "generation should not be null");
        Objects.requireNonNull(adapter, "adapter should not be null");
    }
}
