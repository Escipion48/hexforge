package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.AggregateRootModel;
import io.github.escipion48.hexforge.model.CrudOperation;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.Access;
import io.github.escipion48.hexforge.model.ProjectSettings;
import io.github.escipion48.hexforge.model.SecondaryPortModel.FinderResult;
import io.github.escipion48.hexforge.model.SourceLocation;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import io.github.escipion48.hexforge.model.ValueObjectModel;
import io.github.escipion48.hexforge.model.spec.CustomRecordSpec;
import io.github.escipion48.hexforge.model.spec.EndpointSpec;
import io.github.escipion48.hexforge.model.spec.ErrorStatusSpec;
import io.github.escipion48.hexforge.model.spec.FinderSpec;
import io.github.escipion48.hexforge.model.spec.ModuleSpec;
import io.github.escipion48.hexforge.model.spec.OperationSpec;
import io.github.escipion48.hexforge.model.spec.PrimaryAdapterSpec;
import io.github.escipion48.hexforge.model.spec.SecondaryPortSpec;
import io.github.escipion48.hexforge.model.spec.ValueObjectSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Rules that relate several elements of a module: references between them, CRUD requirements,
 * endpoints and generated class names. Runs on the resolved model, using the spec for positions.
 */
final class ModuleRules {

    private static final Pattern PATH_VARIABLE = Pattern.compile("\\{([^{}]*)}");
    private static final String REQUESTER = "requester";
    private final ModuleSpec spec;
    private final ModuleModel model;
    private final Optional<ProjectSettings> settings;
    private final Diagnostics diagnostics;

    ModuleRules(
            ModuleSpec spec,
            ModuleModel model,
            Optional<ProjectSettings> settings,
            Diagnostics diagnostics) {
        this.spec = spec;
        this.model = model;
        this.settings = settings;
        this.diagnostics = diagnostics;
    }

    void check() {
        checkCollisions();
        checkValueObjectCycles();
        checkSecondaryPorts();
        checkCrud();
        checkEndpoints();
        checkRestKeys();
    }

    // ---- generated class names ------------------------------------------------------------

    private void checkCollisions() {
        Map<String, String> classes = new HashMap<>();
        spec.valueObjects()
                .forEach(v -> register(classes, v.name(), "valueObject " + v.name(), v.at()));
        spec.aggregateRoots()
                .forEach(a -> register(classes, a.name(), "aggregateRoot " + a.name(), a.at()));
        spec.entities().forEach(e -> register(classes, e.name(), "entity " + e.name(), e.at()));
        spec.services().forEach(s -> register(classes, s.name(), "service " + s.name(), s.at()));
        spec.domainEvents()
                .forEach(e -> register(classes, e.name(), "domainEvent " + e.name(), e.at()));
        registerOperations(classes, model.commands(), spec.commands(), "command");
        registerOperations(classes, model.queries(), spec.queryModels(), "queryModel");
        spec.secondaryPorts()
                .forEach(p -> register(classes, p.name(), "secondaryPort " + p.name(), p.at()));
        spec.primaryAdapters()
                .forEach(a -> register(classes, a.name(), "primaryAdapter " + a.name(), a.at()));
        for (String exception : model.exceptions()) {
            register(classes, exception, "exception " + exception, exceptionLocation(exception));
        }
        for (PrimaryAdapterSpec adapter : spec.primaryAdapters()) {
            adapter.requests()
                    .forEach(r -> register(classes, r.name(), "request " + r.name(), r.at()));
            adapter.responses()
                    .forEach(r -> register(classes, r.name(), "response " + r.name(), r.at()));
        }
    }

    private void registerOperations(
            Map<String, String> classes,
            List<OperationModel> operations,
            List<OperationSpec> specs,
            String key) {
        for (int i = 0; i < operations.size(); i++) {
            OperationModel operation = operations.get(i);
            SourceLocation at = specs.get(i).at();
            String origin = key + " " + operation.name();
            register(classes, operation.inputClass(), origin, at);
            register(classes, operation.useCaseClass(), origin, at);
            register(classes, operation.serviceClass(), origin, at);
        }
    }

    private void register(
            Map<String, String> classes, String className, String origin, SourceLocation at) {
        String previous = classes.putIfAbsent(className, origin);
        if (previous != null) {
            diagnostics.error(
                    RuleCodes.NAME_COLLISION,
                    "class " + className + " is generated by both " + previous + " and " + origin,
                    at);
        }
    }

    private SourceLocation exceptionLocation(String exception) {
        for (OperationSpec operation : operations()) {
            boolean declares =
                    operation.throwsNames().stream()
                            .anyMatch(
                                    name -> OperationModel.exceptionClass(name).equals(exception));
            boolean loadsById =
                    operation.crud() != null
                            && CrudOperation.fromKeyword(operation.crud()).loadsById();
            if (declares || loadsById) {
                return operation.at();
            }
        }
        return spec.at();
    }

    // ---- value objects --------------------------------------------------------------------

    private void checkValueObjectCycles() {
        Map<String, List<String>> edges = new LinkedHashMap<>();
        for (ValueObjectModel valueObject : model.valueObjects()) {
            if (valueObject instanceof ValueObjectModel.RecordType(var name, var fields)) {
                List<String> targets = new ArrayList<>();
                fields.forEach(f -> collectValueObjects(f.type(), targets));
                edges.putIfAbsent(name, targets);
            }
        }
        List<String> order = new ArrayList<>(edges.keySet());
        for (String start : order) {
            Optional<List<String>> cycle =
                    findPath(start, start, edges, new ArrayList<>(), new HashMap<>());
            boolean firstOfCycle =
                    cycle.isPresent()
                            && cycle.get().stream().mapToInt(order::indexOf).min().orElseThrow()
                                    >= order.indexOf(start);
            if (firstOfCycle) {
                diagnostics.error(
                        RuleCodes.VALUE_OBJECT_CYCLE,
                        "value objects form a cycle: "
                                + start
                                + " -> "
                                + String.join(" -> ", cycle.get()),
                        valueObjectLocation(start));
            }
        }
    }

    private SourceLocation valueObjectLocation(String name) {
        return spec.valueObjects().stream()
                .filter(v -> v.name().equals(name))
                .map(ValueObjectSpec::at)
                .findFirst()
                .orElse(spec.at());
    }

    private static Optional<List<String>> findPath(
            String current,
            String target,
            Map<String, List<String>> edges,
            List<String> path,
            Map<String, Boolean> visited) {
        for (String next : edges.getOrDefault(current, List.of())) {
            path.add(next);
            if (next.equals(target)) {
                return Optional.of(List.copyOf(path));
            }
            if (visited.putIfAbsent(next, Boolean.TRUE) == null) {
                Optional<List<String>> found = findPath(next, target, edges, path, visited);
                if (found.isPresent()) {
                    return found;
                }
            }
            path.removeLast();
        }
        return Optional.empty();
    }

    private static void collectValueObjects(TypeRef type, List<String> into) {
        switch (type) {
            case TypeRef.Declared(var name, var kind) when kind == DeclaredKind.VALUE_OBJECT ->
                    into.add(name);
            case TypeRef.Collection(var _, var element) -> collectValueObjects(element, into);
            default -> {
                // other types cannot close a cycle between value objects
            }
        }
    }

    // ---- secondary ports ------------------------------------------------------------------

    private void checkSecondaryPorts() {
        for (SecondaryPortSpec port : spec.secondaryPorts()) {
            Optional<AggregateRootModel> root =
                    model.aggregateRoot().filter(r -> r.name().equals(port.aggregate()));
            if (root.isEmpty()) {
                if (spec.aggregateRoots().stream()
                        .noneMatch(r -> r.name().equals(port.aggregate()))) {
                    diagnostics.error(
                            RuleCodes.UNKNOWN_AGGREGATE,
                            "secondaryPort '"
                                    + port.name()
                                    + "': '"
                                    + port.aggregate()
                                    + "' is not the aggregateRoot of this module",
                            port.at());
                }
                continue;
            }
            for (FinderSpec finder : port.finders()) {
                checkFinder(finder, root.get());
            }
        }
    }

    private void checkFinder(FinderSpec finder, AggregateRootModel root) {
        for (String by : finder.by()) {
            boolean known =
                    root.identity().name().equals(by)
                            || root.fields().stream().anyMatch(f -> f.name().equals(by));
            if (!known) {
                diagnostics.error(
                        RuleCodes.UNKNOWN_FINDER_FIELD,
                        "finder '"
                                + finder.name()
                                + "': '"
                                + by
                                + "' is not a field of "
                                + root.name(),
                        finder.at());
            }
        }
        FinderResult result = FinderResult.valueOf(finder.returns().toUpperCase(Locale.ROOT));
        String name = finder.name();
        boolean matches;
        if (name.startsWith("existsBy")) {
            matches = result == FinderResult.EXISTS;
        } else if (name.startsWith("findAllBy")) {
            matches = result == FinderResult.LIST;
        } else {
            matches = result != FinderResult.EXISTS;
        }
        if (!matches) {
            diagnostics.error(
                    RuleCodes.FINDER_RETURNS,
                    "finder '"
                            + name
                            + "': returns "
                            + finder.returns()
                            + " does not match its name (existsBy: exists, findAllBy: list,"
                            + " findBy: optional or list)",
                    finder.at());
        }
    }

    // ---- crud -----------------------------------------------------------------------------

    private void checkCrud() {
        List<OperationModel> operations = new ArrayList<>(model.commands());
        operations.addAll(model.queries());
        List<OperationSpec> specs = operations();
        for (int i = 0; i < operations.size(); i++) {
            OperationModel operation = operations.get(i);
            if (operation.crud().isPresent()) {
                checkCrud(operation, operation.crud().get(), specs.get(i).at());
            }
        }
    }

    private void checkCrud(OperationModel operation, CrudOperation crud, SourceLocation at) {
        String what =
                "'" + operation.name() + "' (crud: " + crud.name().toLowerCase(Locale.ROOT) + ")";
        if (model.aggregateRoot().isEmpty()) {
            diagnostics.error(
                    RuleCodes.CRUD_REQUIRES_PORT,
                    what + " needs an aggregateRoot and a secondaryPort storing it",
                    at);
            return;
        }
        AggregateRootModel root = model.aggregateRoot().get();
        if (model.secondaryPorts().stream().noneMatch(p -> p.aggregate().equals(root.name()))) {
            diagnostics.error(
                    RuleCodes.CRUD_REQUIRES_PORT,
                    what + " needs a secondaryPort with aggregate: " + root.name(),
                    at);
        }
        if (crud == CrudOperation.UPDATE && !root.versioned()) {
            diagnostics.error(
                    RuleCodes.CRUD_REQUIRES_VERSION,
                    what + " needs 'version: true' on " + root.name() + " for optimistic locking",
                    at);
        }
        checkCrudShape(operation, crud, root, what, at);
    }

    /**
     * A crud operation carries exactly what its generated body uses, so the body never guesses and
     * never ignores an input (an ignored {@code requester} would silently skip a rule).
     */
    private void checkCrudShape(
            OperationModel operation,
            CrudOperation crud,
            AggregateRootModel root,
            String what,
            SourceLocation at) {
        List<String> problems = new ArrayList<>();
        switch (crud) {
            case CREATE -> checkCreate(operation, root, problems);
            case UPDATE -> checkUpdate(operation, root, problems);
            case READ -> requireExactly(operation, List.of(root.identity()), root, problems);
            case DELETE -> {
                requireExactly(operation, List.of(root.identity()), root, problems);
                requireVoid(operation, problems);
            }
            case LIST -> checkPage(operation, root, TypeRef.PageKind.PAGED, problems);
            case SLICE -> checkPage(operation, root, TypeRef.PageKind.SLICE, problems);
        }
        if (!problems.isEmpty()) {
            diagnostics.error(RuleCodes.CRUD_SHAPE, what + " " + String.join("; ", problems), at);
        }
    }

    /** Every field of the aggregate; returns the new identity or nothing. */
    private static void checkCreate(
            OperationModel operation, AggregateRootModel root, List<String> problems) {
        TypeRef identityType = root.identity().type();
        requireExactly(operation, root.createParameters(), root, problems);
        if (operation.returns().map(t -> !t.equals(identityType)).orElse(false)) {
            problems.add("returns the new identity (" + identityType.javaName() + ") or nothing");
        }
    }

    /** The identity plus fields of the aggregate to replace; returns nothing. */
    private static void checkUpdate(
            OperationModel operation, AggregateRootModel root, List<String> problems) {
        FieldModel identity = root.identity();
        requireIdentity(operation, identity, root, problems);
        operation.fields().stream()
                .filter(field -> !field.name().equals(identity.name()))
                .filter(field -> root.fields().stream().noneMatch(f -> sameShape(f, field)))
                .forEach(field ->
                        problems.add(
                                "'"
                                        + field.name()
                                        + "' is not a field of "
                                        + root.name()
                                        + " with the same type"));
        requireVoid(operation, problems);
    }

    /** Only a {@code Pageable}; returns a page or slice of the aggregate. */
    private static void checkPage(
            OperationModel operation,
            AggregateRootModel root,
            TypeRef.PageKind kind,
            List<String> problems) {
        TypeRef page =
                new TypeRef.PageResult(
                        kind, new TypeRef.Declared(root.name(), DeclaredKind.AGGREGATE_ROOT));
        boolean onlyPageable =
                operation.fields().size() == 1
                        && operation.fields().getFirst().type() instanceof TypeRef.PageRequest;
        if (!onlyPageable || !operation.returns().map(page::equals).orElse(false)) {
            problems.add("needs exactly one Pageable field and returns: " + page.javaName());
        }
    }

    private static void requireExactly(
            OperationModel operation,
            List<FieldModel> expected,
            AggregateRootModel root,
            List<String> problems) {
        List<String> missing = new ArrayList<>();
        for (FieldModel field : expected) {
            if (operation.field(field.name()).filter(f -> sameShape(f, field)).isEmpty()) {
                missing.add(field.name() + ": " + typeText(field));
            }
        }
        if (!missing.isEmpty()) {
            problems.add(
                    "needs the fields of "
                            + root.name()
                            + " with the same types: "
                            + String.join(", ", missing));
        }
        List<String> extra =
                operation.fields().stream()
                        .map(FieldModel::name)
                        .filter(name -> expected.stream().noneMatch(f -> f.name().equals(name)))
                        .toList();
        if (!extra.isEmpty()) {
            problems.add(
                    "has fields its generated body would ignore ("
                            + String.join(", ", extra)
                            + "); remove crud to write the body with TDD");
        }
    }

    private static void requireIdentity(
            OperationModel operation,
            FieldModel identity,
            AggregateRootModel root,
            List<String> problems) {
        if (operation.field(identity.name()).filter(f -> sameShape(f, identity)).isEmpty()) {
            problems.add(
                    "needs a field '"
                            + identity.name()
                            + ": "
                            + identity.type().javaName()
                            + "' matching the identity of "
                            + root.name());
        }
    }

    private static void requireVoid(OperationModel operation, List<String> problems) {
        if (operation.returns().isPresent()) {
            problems.add("returns nothing (Void)");
        }
    }

    private static boolean sameShape(FieldModel a, FieldModel b) {
        return a.name().equals(b.name())
                && a.type().equals(b.type())
                && a.nullable() == b.nullable();
    }

    private static String typeText(FieldModel field) {
        return field.type().javaName() + (field.nullable() ? "?" : "");
    }

    // ---- rest kit keys --------------------------------------------------------------------

    /** References of {@code errors}, {@code requests} and {@code responses} (KITS.md, rest). */
    private void checkRestKeys() {
        for (PrimaryAdapterSpec adapter : spec.primaryAdapters()) {
            for (ErrorStatusSpec error : adapter.errors()) {
                if (!model.exceptions().contains(OperationModel.exceptionClass(error.name()))) {
                    diagnostics.error(
                            RuleCodes.UNKNOWN_EXCEPTION,
                            "errors: '"
                                    + error.name()
                                    + "' is not thrown by any command or queryModel of this module",
                            error.at());
                }
            }
            adapter.requests().forEach(this::checkRequest);
            adapter.responses().forEach(this::checkResponse);
        }
    }

    private void checkRequest(CustomRecordSpec request) {
        Optional<OperationModel> operation =
                Stream.concat(model.commands().stream(), model.queries().stream())
                        .filter(o -> o.name().equals(request.source()))
                        .findFirst();
        if (operation.isEmpty()) {
            diagnostics.error(
                    RuleCodes.UNKNOWN_OPERATION,
                    "request '"
                            + request.name()
                            + "': '"
                            + request.source()
                            + "' is not a command or queryModel of this module",
                    request.at());
            return;
        }
        checkFields(request, operation.get().fields().stream().map(FieldModel::name).toList());
    }

    private void checkResponse(CustomRecordSpec response) {
        Optional<List<String>> fields = fieldNames(response.source());
        if (fields.isEmpty()) {
            diagnostics.error(
                    RuleCodes.UNKNOWN_TYPE,
                    "response '"
                            + response.name()
                            + "': '"
                            + response.source()
                            + "' is not an aggregateRoot, entity or record valueObject of this module",
                    response.at());
            return;
        }
        checkFields(response, fields.get());
    }

    private void checkFields(CustomRecordSpec custom, List<String> available) {
        List<String> unknown =
                custom.fields().stream().filter(f -> !available.contains(f)).toList();
        if (!unknown.isEmpty()) {
            diagnostics.error(
                    RuleCodes.UNKNOWN_FIELD,
                    "'"
                            + custom.name()
                            + "': "
                            + String.join(", ", unknown)
                            + (unknown.size() == 1 ? " is not a field" : " are not fields")
                            + " of "
                            + custom.source(),
                    custom.at());
        }
    }

    /** Field names (identity included) of a type a response can be built from. */
    private Optional<List<String>> fieldNames(String type) {
        Optional<List<String>> aggregate =
                model.aggregateRoot()
                        .filter(a -> a.name().equals(type))
                        .map(a -> names(a.identity(), a.fields()));
        Optional<List<String>> entity =
                model.entities().stream()
                        .filter(e -> e.name().equals(type))
                        .findFirst()
                        .map(e -> names(e.identity(), e.fields()));
        Optional<List<String>> recordType =
                model.valueObjects().stream()
                        .filter(v -> v.name().equals(type))
                        .filter(ValueObjectModel.RecordType.class::isInstance)
                        .map(ValueObjectModel.RecordType.class::cast)
                        .findFirst()
                        .map(v -> v.fields().stream().map(FieldModel::name).toList());
        return aggregate.or(() -> entity).or(() -> recordType);
    }

    private static List<String> names(FieldModel identity, List<FieldModel> fields) {
        List<String> names = new ArrayList<>();
        names.add(identity.name());
        fields.forEach(f -> names.add(f.name()));
        return names;
    }

    // ---- endpoints ------------------------------------------------------------------------

    private void checkEndpoints() {
        Map<String, OperationModel> operations = new HashMap<>();
        model.commands().forEach(c -> operations.put(c.name(), c));
        model.queries().forEach(q -> operations.putIfAbsent(q.name(), q));
        Map<String, SourceLocation> routes = new HashMap<>();
        for (PrimaryAdapterSpec adapter : spec.primaryAdapters()) {
            for (EndpointSpec endpoint : adapter.endpoints()) {
                String path = fullPath(adapter, endpoint);
                String what = "endpoint " + endpoint.method() + " " + path;
                OperationModel handled = operations.get(endpoint.handles());
                if (handled == null) {
                    diagnostics.error(
                            RuleCodes.UNKNOWN_HANDLES,
                            what
                                    + ": '"
                                    + endpoint.handles()
                                    + "' is not a command or queryModel of this module",
                            endpoint.at());
                } else {
                    checkPathVariables(path, what, handled, endpoint.at());
                    checkOwnership(endpoint, handled);
                }
                String route =
                        endpoint.method() + " " + PATH_VARIABLE.matcher(path).replaceAll("{}");
                SourceLocation previous = routes.putIfAbsent(route, endpoint.at());
                if (previous != null) {
                    diagnostics.error(
                            RuleCodes.ENDPOINT_DUPLICATE,
                            what + " is already declared at " + previous,
                            endpoint.at());
                }
            }
        }
    }

    private void checkPathVariables(
            String path, String what, OperationModel handled, SourceLocation at) {
        Set<String> seen = new LinkedHashSet<>();
        Matcher variables = PATH_VARIABLE.matcher(path);
        while (variables.find()) {
            String name = variables.group(1);
            if (!Identifiers.isMemberName(name)) {
                diagnostics.error(
                        RuleCodes.PATH_VARIABLE,
                        what + ": '{" + name + "}' is not a valid variable name",
                        at);
            } else if (!seen.add(name)) {
                diagnostics.error(
                        RuleCodes.PATH_VARIABLE, what + ": {" + name + "} appears twice", at);
            } else if (handled.field(name).isEmpty()) {
                diagnostics.error(
                        RuleCodes.PATH_VARIABLE,
                        what + ": {" + name + "} is not a field of " + handled.inputClass(),
                        at);
            }
        }
        String rest = PATH_VARIABLE.matcher(path).replaceAll("");
        if (rest.contains("{") || rest.contains("}")) {
            diagnostics.error(RuleCodes.PATH_VARIABLE, what + ": unbalanced braces", at);
        }
    }

    private void checkOwnership(EndpointSpec endpoint, OperationModel handled) {
        if (!Access.OWNER_OR_ADMIN.keyword().equals(endpoint.access())) {
            return;
        }
        Optional<FieldModel> requester = handled.field(REQUESTER);
        if (requester.isEmpty()) {
            diagnostics.error(
                    RuleCodes.OWNER_REQUIRES_REQUESTER,
                    "'"
                            + handled.name()
                            + "' is handled by an owner-or-admin endpoint, so "
                            + handled.inputClass()
                            + " needs a field 'requester' with the security principal",
                    endpoint.at());
            return;
        }
        Optional<String> principal = settings.flatMap(ProjectSettings::securityPrincipal);
        if (principal.isPresent()
                && !requester.get().type().equals(new TypeRef.External(principal.get()))) {
            diagnostics.error(
                    RuleCodes.REQUESTER_TYPE,
                    handled.inputClass()
                            + ".requester should be ext:"
                            + principal.get()
                            + " (securityPrincipal in .hexforge/project.yaml)",
                    endpoint.at());
        }
    }

    private static String fullPath(PrimaryAdapterSpec adapter, EndpointSpec endpoint) {
        String path = (adapter.path() == null ? "" : adapter.path()) + endpoint.path();
        return path.isEmpty() ? "/" : path;
    }

    private List<OperationSpec> operations() {
        List<OperationSpec> operations = new ArrayList<>(spec.commands());
        operations.addAll(spec.queryModels());
        return operations;
    }
}
