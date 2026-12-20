package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.Fields.Holder;
import io.github.escipion48.hexforge.engine.view.ClassView;
import io.github.escipion48.hexforge.engine.view.DomainServiceView;
import io.github.escipion48.hexforge.engine.view.FieldView;
import io.github.escipion48.hexforge.engine.view.SimpleTypeView;
import io.github.escipion48.hexforge.model.AggregateRootModel;
import io.github.escipion48.hexforge.model.CrudOperation;
import io.github.escipion48.hexforge.model.DomainEventModel;
import io.github.escipion48.hexforge.model.DomainServiceModel;
import io.github.escipion48.hexforge.model.EntityModel;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.MethodModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.ValueObjectModel;
import java.util.ArrayList;
import java.util.List;

/** Generates the domain layer (GENERATED_CODE.md, "Domain"). */
final class DomainGenerator {

    private static final String NOT_FOUND_SUFFIX = "NotFoundException";

    private final GenerationContext context;
    private final ModulePackages packages;

    DomainGenerator(GenerationContext context) {
        this.context = context;
        this.packages = context.packages();
    }

    void generate() {
        moduleInfo();
        context.module().valueObjects().forEach(this::valueObject);
        context.module().aggregateRoot().ifPresent(this::aggregateRoot);
        context.module().entities().forEach(this::entity);
        context.module().services().forEach(this::service);
        context.module().domainEvents().forEach(this::domainEvent);
        context.module().exceptions().forEach(this::exception);
    }

    private void moduleInfo() {
        Imports imports = context.imports(packages.root(), GenerationContext.PACKAGE_INFO);
        String annotation =
                "@"
                        + imports.use("org.springframework.modulith.ApplicationModule")
                        + "(displayName = "
                        + Fields.literal(context.module().displayName())
                        + ")";
        context.write(
                packages.root(),
                GenerationContext.PACKAGE_INFO,
                "java/package-info.jte",
                new SimpleTypeView(
                        packages.root(),
                        imports,
                        List.of(annotation),
                        GenerationContext.PACKAGE_INFO,
                        List.of(),
                        context.module().displayName() + " module."));
    }

    private void valueObject(ValueObjectModel valueObject) {
        Imports imports = context.imports(packages.domain(), valueObject.name());
        String annotation = "@" + imports.use("org.jmolecules.ddd.annotation.ValueObject");
        switch (valueObject) {
            case ValueObjectModel.EnumType(String name, List<String> values) ->
                    context.write(
                            packages.domain(),
                            name,
                            "java/enum.jte",
                            new SimpleTypeView(
                                    packages.domain(),
                                    imports,
                                    List.of(annotation),
                                    name,
                                    values,
                                    null));
            case ValueObjectModel.RecordType(String name, List<FieldModel> fields) ->
                    context.writeRecord(
                            packages.domain(), name, List.of(annotation), fields, imports);
        }
    }

    private void aggregateRoot(AggregateRootModel root) {
        writeClass(
                root.name(),
                "org.jmolecules.ddd.annotation.AggregateRoot",
                root.identity(),
                root.versioned(),
                root.fields(),
                updateFields(root),
                root.behaviors());
    }

    private void entity(EntityModel entity) {
        writeClass(
                entity.name(),
                "org.jmolecules.ddd.annotation.Entity",
                entity.identity(),
                false,
                entity.fields(),
                List.of(),
                entity.behaviors());
    }

    /** Fields of the first {@code crud: update} command, which {@code update(...)} replaces. */
    private List<FieldModel> updateFields(AggregateRootModel root) {
        return context.module().commands().stream()
                .filter(c -> c.crud().filter(CrudOperation.UPDATE::equals).isPresent())
                .findFirst()
                .map(OperationModel::fields)
                .orElse(List.of())
                .stream()
                .filter(f -> !f.name().equals(root.identity().name()))
                .map(f ->
                        root.fields().stream()
                                .filter(r -> r.name().equals(f.name()))
                                .findFirst()
                                .orElse(f))
                .toList();
    }

    private void writeClass(
            String name,
            String stereotype,
            FieldModel identity,
            boolean versioned,
            List<FieldModel> fields,
            List<FieldModel> updateFields,
            List<MethodModel> behaviors) {
        Imports imports = context.imports(packages.domain(), name);
        boolean lombok = context.settings().lombok();
        List<String> annotations = new ArrayList<>();
        annotations.add("@" + imports.use(stereotype));
        if (lombok) {
            annotations.add("@" + imports.use("lombok.Getter"));
        }
        String identityAnnotation = "@" + imports.use("org.jmolecules.ddd.annotation.Identity");
        boolean generatedIdentity = identity.type().is(ScalarType.UUID);
        FieldView identityView = Fields.view(identity, imports, Holder.CLASS);
        List<FieldView> fieldViews = views(fields, imports);
        List<FieldView> updateViews = views(updateFields, imports);
        context.write(
                packages.domain(),
                name,
                "java/class.jte",
                new ClassView(
                        packages.domain(),
                        imports.withChecks(),
                        annotations,
                        name,
                        lombok,
                        identityView,
                        identityAnnotation,
                        versioned,
                        fieldViews,
                        generatedIdentity,
                        updateViews,
                        behaviors.stream().map(m -> Methods.view(m, imports)).toList()));
    }

    private static List<FieldView> views(List<FieldModel> fields, Imports imports) {
        return fields.stream().map(f -> Fields.view(f, imports, Holder.CLASS)).toList();
    }

    private void service(DomainServiceModel service) {
        Imports imports = context.imports(packages.domain(), service.name());
        context.write(
                packages.domain(),
                service.name(),
                "java/domain-service.jte",
                new DomainServiceView(
                        packages.domain(),
                        imports,
                        List.of("@" + imports.use("org.jmolecules.ddd.annotation.Service")),
                        service.name(),
                        service.methods().stream().allMatch(MethodModel::isStatic),
                        service.methods().stream().map(m -> Methods.view(m, imports)).toList()));
    }

    private void domainEvent(DomainEventModel event) {
        Imports imports = context.imports(packages.domainEvent(), event.name());
        List<String> annotations = new ArrayList<>();
        annotations.add("@" + imports.use("org.jmolecules.event.annotation.DomainEvent"));
        if (event.exposed()) {
            annotations.add(
                    "@"
                            + imports.use("org.springframework.modulith.NamedInterface")
                            + "(\"events\")");
        }
        context.writeRecord(
                packages.domainEvent(), event.name(), annotations, event.fields(), imports);
    }

    private void exception(String name) {
        Imports imports = context.imports(packages.domain(), name);
        List<String> values = new ArrayList<>();
        String text = "Domain exception of the " + context.module().displayName() + " module.";
        if (name.endsWith(NOT_FOUND_SUFFIX)) {
            String owner = name.substring(0, name.length() - NOT_FOUND_SUFFIX.length());
            var root = context.module().aggregateRoot().filter(a -> a.name().equals(owner));
            if (root.isPresent()) {
                values.add(imports.type(root.get().identity().type()));
                text = "No " + owner + " exists with the given id.";
            }
        }
        context.write(
                packages.domain(),
                name,
                "java/exception.jte",
                new SimpleTypeView(packages.domain(), imports, List.of(), name, values, text));
    }
}
