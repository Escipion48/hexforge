package io.github.escipion48.hexforge.kits.rest;

import io.github.escipion48.hexforge.engine.kit.AdapterKit;
import io.github.escipion48.hexforge.engine.kit.Direction;
import io.github.escipion48.hexforge.engine.kit.KitContext;
import io.github.escipion48.hexforge.engine.kit.KitInput;
import io.github.escipion48.hexforge.model.CustomRecordModel;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.EndpointModel;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** HTTP controllers with Spring MVC (docs/KITS.md, {@code rest}). */
public final class RestKit implements AdapterKit {

    static final String ID = "rest";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public Direction direction() {
        return Direction.IN;
    }

    @Override
    public List<Diagnostic> validate(KitInput input) {
        PrimaryAdapterModel adapter = (PrimaryAdapterModel) input.adapter();
        RestModel rest = new RestModel(input.module(), adapter);
        List<Diagnostic> diagnostics = new ArrayList<>();
        if (adapter.endpoints().isEmpty()) {
            diagnostics.add(
                    Diagnostic.error(
                            "missing-endpoints",
                            "'" + adapter.name() + "': the rest kit needs at least one endpoint",
                            adapter.at()));
        }
        checkStatuses(input.module(), adapter, rest, diagnostics);
        for (CustomRecordModel request : adapter.requests()) {
            rest.operation(request.source())
                    .ifPresent(operation -> checkRequest(request, operation, rest, diagnostics));
        }
        return List.copyOf(diagnostics);
    }

    /** Every exception a handled operation throws needs a status, except the automatic ones. */
    private static void checkStatuses(
            ModuleModel module,
            PrimaryAdapterModel adapter,
            RestModel rest,
            List<Diagnostic> diagnostics) {
        Set<String> reported = new LinkedHashSet<>();
        for (EndpointModel endpoint : adapter.endpoints()) {
            OperationModel operation = rest.operation(endpoint.handles()).orElseThrow();
            for (String exception : operation.exceptions()) {
                boolean automatic =
                        module.aggregateRoot()
                                .filter(a -> a.notFoundException().equals(exception))
                                .isPresent();
                if (!automatic
                        && !adapter.errors().containsKey(exception)
                        && reported.add(exception)) {
                    String name =
                            exception.substring(
                                    0,
                                    exception.length() - OperationModel.EXCEPTION_SUFFIX.length());
                    diagnostics.add(
                            Diagnostic.error(
                                    "unmapped-exception",
                                    "'"
                                            + adapter.name()
                                            + "': "
                                            + operation.name()
                                            + " throws "
                                            + name
                                            + "; give it an HTTP status in errors (e.g. errors: { "
                                            + name
                                            + ": 409 })",
                                    endpoint.at()));
                }
            }
        }
    }

    /** Body fields left out of a custom request are passed as null, so they must be nullable. */
    private static void checkRequest(
            CustomRecordModel request,
            OperationModel operation,
            RestModel rest,
            List<Diagnostic> diagnostics) {
        List<String> required =
                rest.bodyFields(operation).stream()
                        .filter(f -> !f.nullable() && !request.fields().contains(f.name()))
                        .map(FieldModel::name)
                        .toList();
        if (!required.isEmpty()) {
            diagnostics.add(
                    Diagnostic.error(
                            "request-field-required",
                            "request '"
                                    + request.name()
                                    + "' leaves out "
                                    + String.join(", ", required)
                                    + ", which "
                                    + operation.inputClass()
                                    + " needs (not nullable)",
                            request.at()));
        }
    }

    @Override
    public void generate(KitContext context) {
        // Generation arrives with the rest templates (M3).
    }
}
