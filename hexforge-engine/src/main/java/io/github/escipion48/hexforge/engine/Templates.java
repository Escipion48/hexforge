package io.github.escipion48.hexforge.engine;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;

/**
 * Renders templates precompiled from a module's {@code src/main/jte} (ADR-0003). The core has its
 * own; every kit creates one for its package.
 */
public final class Templates {

    private static final String CORE_PACKAGE = "io.github.escipion48.hexforge.engine.jte";

    private final TemplateEngine engine;

    /**
     * @param packageName package the jte-maven-plugin compiled the templates into
     * @param classLoader loader that sees those classes (the kit's own)
     */
    public Templates(String packageName, ClassLoader classLoader) {
        this.engine =
                TemplateEngine.createPrecompiled(null, ContentType.Plain, classLoader, packageName);
    }

    static Templates core() {
        return new Templates(CORE_PACKAGE, Templates.class.getClassLoader());
    }

    /** Renders {@code name} (e.g. {@code java/record.jte}) with its single parameter. */
    public String render(String name, Object model) {
        StringOutput output = new StringOutput();
        engine.render(name, model, output);
        return output.toString();
    }
}
