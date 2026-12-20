package io.github.escipion48.hexforge.engine.kit;

import io.github.escipion48.hexforge.model.AdapterModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.util.Objects;
import java.util.Optional;

/**
 * What a kit validates: the resolved module, the project settings when known, and the adapter it
 * builds.
 */
public record KitInput(
        ModuleModel module, Optional<ProjectSettings> settings, AdapterModel adapter) {

    public KitInput {
        Objects.requireNonNull(module, "module should not be null");
        Objects.requireNonNull(settings, "settings should not be null");
        Objects.requireNonNull(adapter, "adapter should not be null");
    }
}
