package io.github.escipion48.hexforge.engine.kit;

import io.github.escipion48.hexforge.model.Diagnostic;
import java.util.List;

/**
 * Builds the infrastructure of one adapter technology (docs/KITS.md). Implementations are found
 * with {@link java.util.ServiceLoader}; they must be stateless and deterministic.
 */
public interface AdapterKit {

    /** Value of the {@code kit} key, e.g. {@code rest}. */
    String id();

    Direction direction();

    /** Kit rules, reported like the language rules. Empty when the adapter is valid. */
    List<Diagnostic> validate(KitInput input);

    /** Writes the adapter's files through the context. Only called on valid input. */
    void generate(KitContext context);
}
