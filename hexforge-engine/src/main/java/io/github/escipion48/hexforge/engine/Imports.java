package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.view.ImportList;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Imports of one generated file. Turns types into the text used in code: the simple name when it
 * can be imported, the qualified name when that simple name already means another type in the file.
 * Types of the module and the file's own class claim their simple names first.
 */
public final class Imports implements ImportList {

    private static final List<String> CHECK_IMPORTS =
            List.of("java.math.BigDecimal", "java.util.Objects", "java.util.regex.Pattern");

    private final String currentPackage;
    private final ModulePackages packages;
    private final Map<String, String> claimed = new HashMap<>();
    private final Set<String> qualifiedNames = new TreeSet<>();
    private boolean checks;

    /**
     * @param className the class generated in this file
     * @param declared every type declared in the module, by simple name
     */
    public Imports(
            ModulePackages packages,
            String currentPackage,
            String className,
            Map<String, DeclaredKind> declared) {
        this.packages = packages;
        this.currentPackage = currentPackage;
        claimed.put(className, currentPackage + "." + className);
        declared.forEach((name, kind) -> claimed.putIfAbsent(name, qualifiedName(name, kind)));
    }

    /** Text for a qualified class name, importing it when possible. */
    public String use(String qualifiedName) {
        int dot = qualifiedName.lastIndexOf('.');
        String packageName = qualifiedName.substring(0, dot);
        String simpleName = qualifiedName.substring(dot + 1);
        String owner = claimed.putIfAbsent(simpleName, qualifiedName);
        if (owner != null && !owner.equals(qualifiedName)) {
            return qualifiedName;
        }
        if (!packageName.equals(currentPackage) && !packageName.equals("java.lang")) {
            qualifiedNames.add(qualifiedName);
        }
        return simpleName;
    }

    /** Text for a type expression, importing what it needs. */
    public String type(TypeRef type) {
        return switch (type) {
            case TypeRef.Scalar(ScalarType scalar) ->
                    scalar.isPrimitive() ? scalar.javaName() : use(scalar.qualifiedName());
            case TypeRef.Declared(String name, DeclaredKind kind) -> use(qualifiedName(name, kind));
            case TypeRef.External(String qualifiedName) -> use(qualifiedName);
            case TypeRef.Collection(var kind, var element) ->
                    use("java.util." + kind.javaName()) + "<" + boxed(element) + ">";
            case TypeRef.PageRequest() -> use(packages.common() + ".Pageable");
            case TypeRef.PageResult(var kind, var element) ->
                    use(packages.common() + "." + kind.javaName()) + "<" + boxed(element) + ">";
        };
    }

    /**
     * Text for the type of a field or parameter; a nullable primitive is boxed ({@code long?} is
     * {@code Long}).
     */
    public String type(TypeRef type, boolean nullable) {
        return nullable ? boxed(type) : type(type);
    }

    private String boxed(TypeRef type) {
        if (type instanceof TypeRef.Scalar(ScalarType scalar) && scalar.isPrimitive()) {
            return scalar.boxedName();
        }
        return type(type);
    }

    /**
     * Imports collected so far, sorted; with {@link #withChecks()} also those field checks may
     * need.
     */
    @Override
    public List<String> all() {
        if (!checks) {
            return List.copyOf(qualifiedNames);
        }
        Set<String> all = new TreeSet<>(qualifiedNames);
        all.addAll(CHECK_IMPORTS);
        return List.copyOf(all);
    }

    /**
     * Adds the imports field checks may need ({@code BigDecimal}, {@code Objects}, {@code
     * Pattern}); the formatter removes those left unused.
     */
    public Imports withChecks() {
        checks = true;
        return this;
    }

    private String qualifiedName(String name, DeclaredKind kind) {
        String packageName =
                kind == DeclaredKind.DOMAIN_EVENT ? packages.domainEvent() : packages.domain();
        return packageName + "." + name;
    }
}
