package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.view.PortView;
import io.github.escipion48.hexforge.engine.view.ServiceView;
import io.github.escipion48.hexforge.engine.view.SimpleTypeView;
import io.github.escipion48.hexforge.engine.view.UseCaseView;
import io.github.escipion48.hexforge.model.AggregateRootModel;
import io.github.escipion48.hexforge.model.CrudOperation;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.SecondaryPortModel;
import io.github.escipion48.hexforge.model.SecondaryPortModel.FinderModel;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import io.github.escipion48.hexforge.model.ValueObjectModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Generates the application layer (GENERATED_CODE.md, "Application"). */
final class ApplicationGenerator {

    private final GenerationContext context;
    private final ModulePackages packages;

    ApplicationGenerator(GenerationContext context) {
        this.context = context;
        this.packages = context.packages();
    }

    void generate() {
        packageInfo(
                packages.portIn(),
                "org.jmolecules.architecture.hexagonal.PrimaryPort",
                "Primary ports: use cases, commands and queries.");
        packageInfo(
                packages.portOut(),
                "org.jmolecules.architecture.hexagonal.SecondaryPort",
                "Secondary ports implemented by adapters.");
        packageInfo(
                packages.service(),
                "org.jmolecules.architecture.hexagonal.Application",
                "Application services implementing the use cases.");
        context.module().commands().forEach(this::operation);
        context.module().queries().forEach(this::operation);
        context.module().secondaryPorts().forEach(this::port);
    }

    private void packageInfo(String packageName, String annotation, String text) {
        Imports imports = context.imports(packageName, GenerationContext.PACKAGE_INFO);
        String used = "@" + imports.use(annotation);
        context.write(
                packageName,
                GenerationContext.PACKAGE_INFO,
                "java/package-info.jte",
                new SimpleTypeView(
                        packageName,
                        imports,
                        List.of(used),
                        GenerationContext.PACKAGE_INFO,
                        List.of(),
                        text));
    }

    private void operation(OperationModel operation) {
        boolean command = operation.kind() == OperationModel.Kind.COMMAND;
        String inputPackage = command ? packages.command() : packages.query();
        Imports recordImports = context.imports(inputPackage, operation.inputClass());
        String stereotype =
                command
                        ? "org.jmolecules.architecture.cqrs.Command"
                        : "org.jmolecules.architecture.cqrs.QueryModel";
        context.writeRecord(
                inputPackage,
                operation.inputClass(),
                List.of("@" + recordImports.use(stereotype)),
                operation.fields(),
                recordImports);
        useCase(operation, inputPackage);
        service(operation, inputPackage);
    }

    private void useCase(OperationModel operation, String inputPackage) {
        Imports imports = context.imports(packages.portIn(), operation.useCaseClass());
        String input = imports.use(inputPackage + "." + operation.inputClass());
        String output = output(operation, imports);
        List<String> exceptions =
                operation.exceptions().stream()
                        .map(e -> imports.use(packages.domain() + "." + e))
                        .toList();
        context.write(
                packages.portIn(),
                operation.useCaseClass(),
                "java/use-case.jte",
                new UseCaseView(
                        packages.portIn(),
                        imports,
                        operation.useCaseClass(),
                        imports.use(packages.common() + ".UseCase"),
                        input,
                        output,
                        exceptions));
    }

    private void service(OperationModel operation, String inputPackage) {
        Imports imports = context.imports(packages.service(), operation.serviceClass());
        boolean lombok = context.settings().lombok();
        String input = imports.use(inputPackage + "." + operation.inputClass());
        String output = output(operation, imports);
        String useCase = imports.use(packages.portIn() + "." + operation.useCaseClass());
        List<String> annotations = new ArrayList<>();
        annotations.add("@" + imports.use("org.springframework.stereotype.Service"));
        String handler =
                operation.kind() == OperationModel.Kind.COMMAND
                        ? "@" + imports.use("org.jmolecules.architecture.cqrs.CommandHandler")
                        : null;

        Optional<CrudOperation> crud = operation.crud();
        Optional<AggregateRootModel> root = context.module().aggregateRoot();
        String aggregate = null;
        String port = null;
        String identity = null;
        String notFound = null;
        String identityGetter = null;
        String readMapping = null;
        String arguments = null;
        if (crud.isPresent() && root.isPresent()) {
            AggregateRootModel aggregateRoot = root.get();
            aggregate = imports.use(packages.domain() + "." + aggregateRoot.name());
            port = imports.use(packages.portOut() + "." + portOf(aggregateRoot).name());
            identity = aggregateRoot.identity().name();
            identityGetter = aggregateRoot.identity().getterName();
            if (crud.get().loadsById()) {
                notFound = imports.use(packages.domain() + "." + aggregateRoot.notFoundException());
            }
            switch (crud.get()) {
                case CREATE -> arguments = inputArguments(aggregateRoot.createParameters());
                case UPDATE ->
                        arguments =
                                inputArguments(
                                        operation.fields().stream()
                                                .filter(f ->
                                                        !f.name()
                                                                .equals(
                                                                        aggregateRoot
                                                                                .identity()
                                                                                .name()))
                                                .toList());
                case READ -> {
                    readMapping = readMapping(operation, aggregateRoot);
                    if (readMapping.equals("record")) {
                        arguments = recordArguments(operation, aggregateRoot);
                    } else if (readMapping.equals("manual")) {
                        context.marker(
                                ModulePackages.sourcePath(
                                                packages.service(),
                                                operation.serviceClass() + ".java")
                                        + ": map "
                                        + aggregateRoot.name()
                                        + " to "
                                        + operation.returns().map(TypeRef::javaName).orElse("Void")
                                        + " manually");
                    }
                }
                default -> {
                    // delete, list and slice need no arguments
                }
            }
            if (lombok) {
                annotations.add("@" + imports.use("lombok.RequiredArgsConstructor"));
            }
        }
        context.write(
                packages.service(),
                operation.serviceClass(),
                "java/service.jte",
                new ServiceView(
                        packages.service(),
                        imports,
                        annotations,
                        operation.serviceClass(),
                        useCase,
                        input,
                        output,
                        handler,
                        lombok,
                        crud.map(c -> c.name().toLowerCase(Locale.ROOT)).orElse(null),
                        aggregate,
                        port,
                        identity,
                        notFound,
                        identityGetter,
                        readMapping,
                        arguments,
                        null));
    }

    /** The aggregate itself, a record value object built from its fields, or manual mapping. */
    private String readMapping(OperationModel operation, AggregateRootModel root) {
        TypeRef returns = operation.returns().orElse(null);
        if (returns instanceof TypeRef.Declared(String name, DeclaredKind kind)) {
            if (kind == DeclaredKind.AGGREGATE_ROOT) {
                return "aggregate";
            }
            Optional<ValueObjectModel.RecordType> valueObject = recordValueObject(name);
            if (valueObject.isPresent()
                    && valueObject.get().fields().stream()
                            .allMatch(f -> stateField(root, f).isPresent())) {
                return "record";
            }
        }
        return "manual";
    }

    private String recordArguments(OperationModel operation, AggregateRootModel root) {
        String name = ((TypeRef.Declared) operation.returns().orElseThrow()).name();
        String variable = Character.toLowerCase(root.name().charAt(0)) + root.name().substring(1);
        return String.join(
                ", ",
                recordValueObject(name).orElseThrow().fields().stream()
                        .map(f ->
                                variable
                                        + "."
                                        + stateField(root, f).orElseThrow().getterName()
                                        + "()")
                        .toList());
    }

    private Optional<ValueObjectModel.RecordType> recordValueObject(String name) {
        return context.module().valueObjects().stream()
                .filter(ValueObjectModel.RecordType.class::isInstance)
                .map(ValueObjectModel.RecordType.class::cast)
                .filter(v -> v.name().equals(name))
                .findFirst();
    }

    /** The identity or field of the aggregate with the same name, type and nullability. */
    private static Optional<FieldModel> stateField(AggregateRootModel root, FieldModel field) {
        List<FieldModel> state = new ArrayList<>();
        state.add(root.identity());
        state.addAll(root.fields());
        return state.stream()
                .filter(s ->
                        s.name().equals(field.name())
                                && s.type().equals(field.type())
                                && s.nullable() == field.nullable())
                .findFirst();
    }

    private static String inputArguments(List<FieldModel> fields) {
        return String.join(", ", fields.stream().map(f -> "input." + f.name() + "()").toList());
    }

    private String output(OperationModel operation, Imports imports) {
        return operation.returns().map(t -> imports.type(t, true)).orElse("Void");
    }

    private SecondaryPortModel portOf(AggregateRootModel root) {
        return context.module().secondaryPorts().stream()
                .filter(p -> p.aggregate().equals(root.name()))
                .findFirst()
                .orElseThrow();
    }

    private void port(SecondaryPortModel port) {
        Imports imports = context.imports(packages.portOut(), port.name());
        AggregateRootModel root = context.module().aggregateRoot().orElseThrow();
        String aggregate = imports.use(packages.domain() + "." + root.name());
        String key = imports.type(root.identity().type(), true);
        List<String> supertypes = new ArrayList<>();
        supertypes.add(
                imports.use(packages.common() + ".EntityPort")
                        + "<"
                        + aggregate
                        + ", "
                        + key
                        + ">");
        if (uses(CrudOperation.DELETE)) {
            supertypes.add(imports.use(packages.common() + ".DeletePort") + "<" + key + ">");
        }
        if (uses(CrudOperation.LIST)) {
            supertypes.add(
                    imports.use(packages.common() + ".PaginatedPort") + "<" + aggregate + ">");
        }
        if (uses(CrudOperation.SLICE)) {
            supertypes.add(imports.use(packages.common() + ".SlicedPort") + "<" + aggregate + ">");
        }
        List<String> finders = new ArrayList<>();
        for (FinderModel finder : port.finders()) {
            String result =
                    switch (finder.returns()) {
                        case OPTIONAL -> imports.use("java.util.Optional") + "<" + aggregate + ">";
                        case LIST -> imports.use("java.util.List") + "<" + aggregate + ">";
                        case EXISTS -> "boolean";
                    };
            List<String> parameters = new ArrayList<>();
            for (String by : finder.by()) {
                FieldModel field =
                        by.equals(root.identity().name())
                                ? root.identity()
                                : root.fields().stream()
                                        .filter(f -> f.name().equals(by))
                                        .findFirst()
                                        .orElseThrow();
                parameters.add(imports.type(field.type(), field.nullable()) + " " + by);
            }
            finders.add(result + " " + finder.name() + "(" + String.join(", ", parameters) + ")");
        }
        context.write(
                packages.portOut(),
                port.name(),
                "java/port.jte",
                new PortView(
                        packages.portOut(),
                        imports,
                        List.of(
                                "@"
                                        + imports.use(
                                                "org.jmolecules.architecture.hexagonal.SecondaryPort")),
                        port.name(),
                        supertypes,
                        finders));
    }

    private boolean uses(CrudOperation crud) {
        List<OperationModel> operations = new ArrayList<>(context.module().commands());
        operations.addAll(context.module().queries());
        return operations.stream().anyMatch(o -> o.crud().filter(crud::equals).isPresent());
    }
}
