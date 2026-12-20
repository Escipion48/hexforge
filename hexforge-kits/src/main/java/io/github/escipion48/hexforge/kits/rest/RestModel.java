package io.github.escipion48.hexforge.kits.rest;

import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.EndpointModel;
import io.github.escipion48.hexforge.model.TypeRef;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * What the rest kit derives from an adapter: which operation each endpoint calls and where each
 * input field comes from (path, principal, paging or body).
 */
final class RestModel {

    static final String REQUESTER = "requester";
    private static final Pattern PATH_VARIABLE = Pattern.compile("\\{([a-z][A-Za-z0-9]*)}");

    private final ModuleModel module;
    private final PrimaryAdapterModel adapter;

    RestModel(ModuleModel module, PrimaryAdapterModel adapter) {
        this.module = module;
        this.adapter = adapter;
    }

    Optional<OperationModel> operation(String name) {
        return Stream.concat(module.commands().stream(), module.queries().stream())
                .filter(o -> o.name().equals(name))
                .findFirst();
    }

    /** Full path of an endpoint: adapter path plus endpoint path. */
    String fullPath(EndpointModel endpoint) {
        return adapter.path().orElse("") + endpoint.path();
    }

    /** Path variables of an endpoint, in order of appearance. */
    List<String> pathVariables(EndpointModel endpoint) {
        Set<String> variables = new LinkedHashSet<>();
        Matcher matcher = PATH_VARIABLE.matcher(fullPath(endpoint));
        while (matcher.find()) {
            variables.add(matcher.group(1));
        }
        return List.copyOf(variables);
    }

    /** Path variables of every endpoint of this adapter that calls the operation. */
    Set<String> pathVariables(OperationModel operation) {
        Set<String> variables = new LinkedHashSet<>();
        adapter.endpoints().stream()
                .filter(e -> e.handles().equals(operation.name()))
                .forEach(e -> variables.addAll(pathVariables(e)));
        return variables;
    }

    /** Fields sent in the request body: not the requester, path variables or paging. */
    List<FieldModel> bodyFields(OperationModel operation) {
        Set<String> path = pathVariables(operation);
        return operation.fields().stream()
                .filter(f -> !f.name().equals(REQUESTER))
                .filter(f -> !path.contains(f.name()))
                .filter(f -> !(f.type() instanceof TypeRef.PageRequest))
                .toList();
    }
}
