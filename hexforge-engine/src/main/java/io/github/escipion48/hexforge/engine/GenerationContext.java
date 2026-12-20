package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.Fields.Holder;
import io.github.escipion48.hexforge.engine.view.FieldView;
import io.github.escipion48.hexforge.engine.view.RecordView;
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

/** State of one generation: the module, where its files go and the files produced so far. */
public final class GenerationContext {

    /** File name, without extension, of a package description. */
    public static final String PACKAGE_INFO = "package-info";

    private final ModuleModel module;
    private final ProjectSettings settings;
    private final ModulePackages packages;
    private final Templates templates;
    private final JavaFormatter formatter;
    private final Map<String, DeclaredKind> declared = new LinkedHashMap<>();
    private final List<GeneratedFile> files = new ArrayList<>();
    private final List<String> markers = new ArrayList<>();

    GenerationContext(
            ModuleModel module,
            ProjectSettings settings,
            Templates templates,
            JavaFormatter formatter) {
        this.module = module;
        this.settings = settings;
        this.packages = new ModulePackages(settings.basePackage(), module.name());
        this.templates = templates;
        this.formatter = formatter;
        for (ValueObjectModel valueObject : module.valueObjects()) {
            declared.put(
                    valueObject.name(),
                    valueObject instanceof ValueObjectModel.EnumType
                            ? DeclaredKind.ENUM
                            : DeclaredKind.VALUE_OBJECT);
        }
        module.aggregateRoot().ifPresent(a -> declared.put(a.name(), DeclaredKind.AGGREGATE_ROOT));
        module.entities().forEach(e -> declared.put(e.name(), DeclaredKind.ENTITY));
        module.domainEvents().forEach(e -> declared.put(e.name(), DeclaredKind.DOMAIN_EVENT));
    }

    public ModuleModel module() {
        return module;
    }

    public ProjectSettings settings() {
        return settings;
    }

    public ModulePackages packages() {
        return packages;
    }

    public Imports imports(String packageName, String className) {
        return new Imports(packages, packageName, className, declared);
    }

    /** Renders and writes a record (value object, event, command or query). */
    public void writeRecord(
            String packageName,
            String name,
            List<String> annotations,
            List<FieldModel> fields,
            Imports imports) {
        List<FieldView> views =
                fields.stream().map(f -> Fields.view(f, imports, Holder.RECORD)).toList();
        write(
                packageName,
                name,
                "java/record.jte",
                new RecordView(packageName, imports.withChecks(), null, annotations, name, views));
    }

    /** Renders a core template, formats it and adds the Java file to the plan. */
    String write(String packageName, String className, String template, Object view) {
        return write(templates, Generator.CORE, packageName, className, template, view);
    }

    /**
     * Renders {@code template} with {@code from} (a kit's own templates), formats the Java source
     * and adds it to the plan.
     *
     * @param origin {@code core} or the kit id, for the report
     * @return the path of the file
     */
    public String write(
            Templates from,
            String origin,
            String packageName,
            String className,
            String template,
            Object view) {
        String path = ModulePackages.sourcePath(packageName, className + ".java");
        String source = formatter.format(path, from.render(template, view));
        files.add(new GeneratedFile(path, source, origin));
        return path;
    }

    /**
     * Adds a non-Java file (e.g. a Liquibase changeset) at {@code path}, relative to the project.
     */
    public void resource(String origin, String path, String content) {
        files.add(new GeneratedFile(path, content, origin));
    }

    /** Records a place left for a human, listed in the generation report. */
    public void marker(String text) {
        markers.add(text);
    }

    GenerationPlan plan() {
        return new GenerationPlan(files, markers);
    }
}
