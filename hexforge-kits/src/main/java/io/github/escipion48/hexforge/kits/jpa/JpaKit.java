package io.github.escipion48.hexforge.kits.jpa;

import io.github.escipion48.hexforge.engine.kit.AdapterKit;
import io.github.escipion48.hexforge.engine.kit.Direction;
import io.github.escipion48.hexforge.engine.kit.KitContext;
import io.github.escipion48.hexforge.engine.kit.KitInput;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.SecondaryPortModel;
import java.util.ArrayList;
import java.util.List;

/** Persistence with Spring Data JPA, Hibernate and Liquibase on PostgreSQL (docs/KITS.md). */
public final class JpaKit implements AdapterKit {

    static final String ID = "jpa";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public Direction direction() {
        return Direction.OUT;
    }

    @Override
    public List<Diagnostic> validate(KitInput input) {
        SecondaryPortModel port = (SecondaryPortModel) input.adapter();
        List<Diagnostic> diagnostics = new ArrayList<>();
        if (port.table().isEmpty()) {
            diagnostics.add(
                    Diagnostic.error(
                            "missing-table",
                            "'"
                                    + port.name()
                                    + "': the jpa kit needs persistence.table (snake_case table name)",
                            port.at()));
        }
        return List.copyOf(diagnostics);
    }

    @Override
    public void generate(KitContext context) {
        // Generation arrives with the jpa templates (M3).
    }
}
