package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A jMolecules domain service.
 *
 * @param utility every method is static, so the class gets a private constructor
 */
public record DomainServiceView(
        String packageName,
        ImportList importList,
        List<String> annotations,
        String name,
        boolean utility,
        List<MethodView> methods) {

    public DomainServiceView {
        annotations = List.copyOf(annotations);
        methods = List.copyOf(methods);
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
