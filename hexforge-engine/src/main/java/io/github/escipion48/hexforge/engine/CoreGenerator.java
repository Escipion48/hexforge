package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.Fields.Holder;
import io.github.escipion48.hexforge.engine.view.FieldView;
import io.github.escipion48.hexforge.engine.view.RecordView;
import io.github.escipion48.hexforge.engine.view.SimpleTypeView;
import io.github.escipion48.hexforge.model.DomainEventModel;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.GeneratedFile;
import io.github.escipion48.hexforge.model.GenerationPlan;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import io.github.escipion48.hexforge.model.ValueObjectModel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates the domain and application layers of a module (GENERATED_CODE.md). Pure: the same
 * module and settings always give the same plan.
 */
public final class CoreGenerator {

    static final String ORIGIN = "core";

    /** Imports every record may need; the formatter removes the unused ones. */
    private static final List<String> CHECK_IMPORTS =
            List.of("java.math.BigDecimal", "java.util.Objects", "java.util.regex.Pattern");

    private final Templates templates = new Templates();
    private final JavaFormatter formatter = new JavaFormatter();

    public GenerationPlan generate(ModuleModel module, ProjectSettings settings) {
        return new Run(module, settings).plan();
    }

    /** State of one generation. */
    private final class Run {
        private final ModuleModel module;
        private final ModulePackages packages;
        private final Map<String, DeclaredKind> declared = new LinkedHashMap<>();
        private final List<GeneratedFile> files = new ArrayList<>();
        private final List<String> markers = new ArrayList<>();

        private Run(ModuleModel module, ProjectSettings settings) {
            this.module = module;
            this.packages = new ModulePackages(settings.basePackage(), module.name());
            module.valueObjects()
                    .forEach(v ->
                            declared.put(
                                    v.name(),
                                    v instanceof ValueObjectModel.EnumType
                                            ? DeclaredKind.ENUM
                                            : DeclaredKind.VALUE_OBJECT));
            module.aggregateRoot()
                    .ifPresent(a -> declared.put(a.name(), DeclaredKind.AGGREGATE_ROOT));
            module.entities().forEach(e -> declared.put(e.name(), DeclaredKind.ENTITY));
            module.domainEvents().forEach(e -> declared.put(e.name(), DeclaredKind.DOMAIN_EVENT));
        }

        private GenerationPlan plan() {
            moduleInfo();
            module.valueObjects().forEach(this::valueObject);
            module.domainEvents().forEach(this::domainEvent);
            module.exceptions().forEach(this::exception);
            return new GenerationPlan(files, markers);
        }

        private void moduleInfo() {
            Imports imports = imports(packages.root(), "package-info");
            String annotation =
                    "@"
                            + imports.use("org.springframework.modulith.ApplicationModule")
                            + "(displayName = "
                            + Fields.literal(module.displayName())
                            + ")";
            write(
                    packages.root(),
                    "package-info",
                    "java/package-info.jte",
                    new SimpleTypeView(
                            packages.root(),
                            imports.all(),
                            List.of(annotation),
                            "package-info",
                            List.of(),
                            module.displayName() + " module."));
        }

        private void valueObject(ValueObjectModel valueObject) {
            Imports imports = imports(packages.domain(), valueObject.name());
            String annotation = "@" + imports.use("org.jmolecules.ddd.annotation.ValueObject");
            switch (valueObject) {
                case ValueObjectModel.EnumType(String name, List<String> values) ->
                        write(
                                packages.domain(),
                                name,
                                "java/enum.jte",
                                new SimpleTypeView(
                                        packages.domain(),
                                        imports.all(),
                                        List.of(annotation),
                                        name,
                                        values,
                                        null));
                case ValueObjectModel.RecordType(String name, List<FieldModel> fields) ->
                        record(packages.domain(), name, null, List.of(annotation), fields, imports);
            }
        }

        private void domainEvent(DomainEventModel event) {
            Imports imports = imports(packages.domainEvent(), event.name());
            List<String> annotations = new ArrayList<>();
            annotations.add("@" + imports.use("org.jmolecules.event.annotation.DomainEvent"));
            if (event.exposed()) {
                annotations.add(
                        "@"
                                + imports.use("org.springframework.modulith.NamedInterface")
                                + "(\"events\")");
            }
            record(
                    packages.domainEvent(),
                    event.name(),
                    null,
                    annotations,
                    event.fields(),
                    imports);
        }

        private void exception(String name) {
            Imports imports = imports(packages.domain(), name);
            List<String> values = new ArrayList<>();
            String text = "Domain exception of the " + module.displayName() + " module.";
            String notFoundOf = name.substring(0, name.length() - "NotFoundException".length());
            boolean notFound =
                    name.endsWith("NotFoundException")
                            && module.aggregateRoot()
                                    .filter(a -> a.name().equals(notFoundOf))
                                    .isPresent();
            if (notFound) {
                values.add(imports.type(module.aggregateRoot().orElseThrow().identity().type()));
                text = "No " + notFoundOf + " exists with the given id.";
            }
            write(
                    packages.domain(),
                    name,
                    "java/exception.jte",
                    new SimpleTypeView(
                            packages.domain(), imports.all(), List.of(), name, values, text));
        }

        private void record(
                String packageName,
                String name,
                String javadoc,
                List<String> annotations,
                List<FieldModel> fields,
                Imports imports) {
            List<FieldView> views =
                    fields.stream().map(f -> Fields.view(f, imports, Holder.RECORD)).toList();
            List<String> allImports = new ArrayList<>(imports.all());
            allImports.addAll(CHECK_IMPORTS);
            write(
                    packageName,
                    name,
                    "java/record.jte",
                    new RecordView(
                            packageName,
                            allImports.stream().distinct().sorted().toList(),
                            javadoc,
                            annotations,
                            name,
                            views));
        }

        private Imports imports(String packageName, String className) {
            return new Imports(packages, packageName, className, declared);
        }

        private void write(String packageName, String className, String template, Object view) {
            String path = ModulePackages.sourcePath(packageName, className + ".java");
            String source = formatter.format(path, templates.render(template, view));
            files.add(new GeneratedFile(path, source, ORIGIN));
        }
    }
}
