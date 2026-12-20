package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.model.GenerationPlan;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;

/**
 * Generates the domain and application layers of a module (GENERATED_CODE.md). Pure: the same
 * module and settings always give the same plan. Reusable and thread-safe.
 */
public final class CoreGenerator {

    static final String ORIGIN = "core";

    private final Templates templates = new Templates();
    private final JavaFormatter formatter = new JavaFormatter();

    public GenerationPlan generate(ModuleModel module, ProjectSettings settings) {
        GenerationContext context = new GenerationContext(module, settings, templates, formatter);
        new DomainGenerator(context).generate();
        new ApplicationGenerator(context).generate();
        return context.plan();
    }
}
