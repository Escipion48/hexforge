package io.github.escipion48.hexforge.engine;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;

/** Renders the templates precompiled from {@code src/main/jte} (ADR-0003). */
public final class Templates {

    private final TemplateEngine engine =
            TemplateEngine.createPrecompiled(
                    null, ContentType.Plain, null, "io.github.escipion48.hexforge.engine.jte");

    /** Renders {@code name} (e.g. {@code java/record.jte}) with its single parameter. */
    public String render(String name, Object model) {
        StringOutput output = new StringOutput();
        engine.render(name, model, output);
        return output.toString();
    }
}
