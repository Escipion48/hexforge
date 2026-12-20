package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A secondary port interface.
 *
 * @param supertypes e.g. {@code EntityPort<User, UUID>}
 * @param finders declarations, e.g. {@code Optional<User> findByUsername(String username)}
 */
public record PortView(
        String packageName,
        ImportList importList,
        List<String> annotations,
        String name,
        List<String> supertypes,
        List<String> finders) {

    public PortView {
        annotations = List.copyOf(annotations);
        supertypes = List.copyOf(supertypes);
        finders = List.copyOf(finders);
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
