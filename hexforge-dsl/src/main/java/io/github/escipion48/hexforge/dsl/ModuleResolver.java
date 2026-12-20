package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.dsl.TypeParser.ParsedType;
import io.github.escipion48.hexforge.model.AggregateRootModel;
import io.github.escipion48.hexforge.model.Constraints;
import io.github.escipion48.hexforge.model.CrudOperation;
import io.github.escipion48.hexforge.model.CustomRecordModel;
import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.DomainEventModel;
import io.github.escipion48.hexforge.model.DomainServiceModel;
import io.github.escipion48.hexforge.model.EntityModel;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.MethodModel;
import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.OperationModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.Access;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.EndpointModel;
import io.github.escipion48.hexforge.model.PrimaryAdapterModel.HttpMethod;
import io.github.escipion48.hexforge.model.ProjectSettings;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.SecondaryPortModel;
import io.github.escipion48.hexforge.model.SecondaryPortModel.FinderModel;
import io.github.escipion48.hexforge.model.SecondaryPortModel.FinderResult;
import io.github.escipion48.hexforge.model.SourceLocation;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import io.github.escipion48.hexforge.model.ValueObjectModel;
import io.github.escipion48.hexforge.model.spec.CustomRecordSpec;
import io.github.escipion48.hexforge.model.spec.EndpointSpec;
import io.github.escipion48.hexforge.model.spec.FieldSpec;
import io.github.escipion48.hexforge.model.spec.FinderSpec;
import io.github.escipion48.hexforge.model.spec.ModuleSpec;
import io.github.escipion48.hexforge.model.spec.OperationSpec;
import io.github.escipion48.hexforge.model.spec.PrimaryAdapterSpec;
import io.github.escipion48.hexforge.model.spec.SecondaryPortSpec;
import io.github.escipion48.hexforge.model.spec.SignatureSpec;
import io.github.escipion48.hexforge.model.spec.TypeSpec;
import io.github.escipion48.hexforge.model.spec.ValueObjectSpec;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Resolves a {@link ModuleSpec} into a {@link ModuleModel}: parses type expressions and signatures,
 * applies defaults and checks the semantic rules of docs/DSL.md ("Validation rules"). Every rule
 * reports a {@link Diagnostic} with a stable code. Cross-reference rules of the module as a whole
 * live in {@link ModuleRules}.
 */
final class ModuleResolver {

    private static final int DEFAULT_STATUS = 200;

    /** Where a type is used; decides which types are allowed. */
    private enum Usage {
        DOMAIN_FIELD,
        IDENTITY,
        COMMAND_FIELD,
        QUERY_FIELD,
        COMMAND_RETURNS,
        QUERY_RETURNS,
        SIGNATURE
    }

    private final ModuleSpec spec;
    private final Diagnostics diagnostics;
    private final TypeParser types;
    private final SignatureParser signatures;

    private ModuleResolver(ModuleSpec spec, Diagnostics diagnostics) {
        this.spec = spec;
        this.diagnostics = diagnostics;
        this.types = new TypeParser(declareTypes());
        this.signatures = new SignatureParser(types);
    }

    static Loaded<ModuleModel> resolve(ModuleSpec spec, Optional<ProjectSettings> settings) {
        Diagnostics diagnostics = new Diagnostics();
        ModuleModel model = new ModuleResolver(spec, diagnostics).resolve();
        new ModuleRules(spec, model, settings, diagnostics).check();
        return Loaded.of(model, diagnostics.all());
    }

    private ModuleModel resolve() {
        if (JavaNames.isKeyword(spec.module())) {
            diagnostics.error(
                    RuleCodes.RESERVED_WORD,
                    "module name '" + spec.module() + "' is a Java keyword",
                    spec.at());
        }
        Optional<AggregateRootModel> aggregateRoot = aggregateRoot();
        return new ModuleModel(
                spec.module(),
                spec.displayName() != null ? spec.displayName() : capitalize(spec.module()),
                spec.valueObjects().stream().map(this::valueObject).toList(),
                aggregateRoot,
                spec.entities().stream().map(this::entity).toList(),
                spec.services().stream()
                        .map(s -> new DomainServiceModel(s.name(), methods(s.methods(), true)))
                        .toList(),
                spec.domainEvents().stream()
                        .map(e ->
                                new DomainEventModel(
                                        e.name(),
                                        fields(e.fields(), Usage.DOMAIN_FIELD),
                                        e.exposed()))
                        .toList(),
                spec.commands().stream()
                        .map(c -> operation(c, OperationModel.Kind.COMMAND, aggregateRoot))
                        .toList(),
                spec.queryModels().stream()
                        .map(q -> operation(q, OperationModel.Kind.QUERY, aggregateRoot))
                        .toList(),
                spec.secondaryPorts().stream().map(this::secondaryPort).toList(),
                spec.primaryAdapters().stream().map(this::primaryAdapter).toList(),
                exceptions(spec, aggregateRoot));
    }

    // ---- names ----------------------------------------------------------------------------

    private Map<String, DeclaredKind> declareTypes() {
        Map<String, DeclaredKind> declared = new LinkedHashMap<>();
        for (ValueObjectSpec valueObject : spec.valueObjects()) {
            DeclaredKind kind =
                    valueObject.isEnum() ? DeclaredKind.ENUM : DeclaredKind.VALUE_OBJECT;
            declare(declared, valueObject.name(), kind, valueObject.at());
        }
        spec.aggregateRoots()
                .forEach(a -> declare(declared, a.name(), DeclaredKind.AGGREGATE_ROOT, a.at()));
        spec.entities().forEach(e -> declare(declared, e.name(), DeclaredKind.ENTITY, e.at()));
        spec.domainEvents()
                .forEach(e -> declare(declared, e.name(), DeclaredKind.DOMAIN_EVENT, e.at()));
        return declared;
    }

    private void declare(
            Map<String, DeclaredKind> declared, String name, DeclaredKind kind, SourceLocation at) {
        checkTypeName(name, at);
        declared.putIfAbsent(name, kind);
    }

    private void checkTypeName(String name, SourceLocation at) {
        if (JavaNames.isReservedType(name)) {
            diagnostics.error(
                    RuleCodes.RESERVED_WORD,
                    "type name '" + name + "' shadows a type of the language or of java.lang",
                    at);
        }
    }

    private void checkMemberName(String name, String what, SourceLocation at) {
        if (JavaNames.isKeyword(name)) {
            diagnostics.error(
                    RuleCodes.RESERVED_WORD, what + " '" + name + "' is a Java keyword", at);
        }
    }

    // ---- domain ---------------------------------------------------------------------------

    private ValueObjectModel valueObject(ValueObjectSpec valueObject) {
        if (valueObject.isEnum()) {
            return new ValueObjectModel.EnumType(valueObject.name(), valueObject.values());
        }
        return new ValueObjectModel.RecordType(
                valueObject.name(), fields(valueObject.fields(), Usage.DOMAIN_FIELD));
    }

    private Optional<AggregateRootModel> aggregateRoot() {
        List<TypeSpec> roots = spec.aggregateRoots();
        for (TypeSpec extra : roots.subList(Math.min(1, roots.size()), roots.size())) {
            diagnostics.error(
                    RuleCodes.MULTIPLE_AGGREGATES,
                    "aggregateRoot '"
                            + extra.name()
                            + "': a module has one aggregate root; move it to its own module",
                    extra.at());
        }
        if (roots.isEmpty()) {
            return Optional.empty();
        }
        TypeSpec root = roots.getFirst();
        FieldModel identity = identity(root);
        return Optional.of(
                new AggregateRootModel(
                        root.name(),
                        identity,
                        root.version(),
                        fields(root.fields(), Usage.DOMAIN_FIELD),
                        methods(root.behaviors(), false)));
    }

    private EntityModel entity(TypeSpec entity) {
        return new EntityModel(
                entity.name(),
                identity(entity),
                fields(entity.fields(), Usage.DOMAIN_FIELD),
                methods(entity.behaviors(), false));
    }

    private FieldModel identity(TypeSpec type) {
        FieldSpec identity = type.identity();
        for (FieldSpec field : type.fields()) {
            if (field.name().equals(identity.name())) {
                diagnostics.error(
                        RuleCodes.DUPLICATE_MEMBER,
                        "field '"
                                + field.name()
                                + "' of "
                                + type.name()
                                + " is already its identity",
                        field.at());
            }
        }
        // An unresolvable identity was already reported; the placeholder keeps the model whole,
        // and the model is discarded because there are errors.
        return field(identity, Usage.IDENTITY)
                .orElseGet(() ->
                        new FieldModel(
                                identity.name(),
                                new TypeRef.External("unresolved.Identity"),
                                false,
                                Constraints.NONE,
                                false));
    }

    private List<MethodModel> methods(List<SignatureSpec> specs, boolean staticAllowed) {
        List<MethodModel> methods = new ArrayList<>();
        for (SignatureSpec signature : specs) {
            try {
                MethodModel method = signatures.parse(signature.text());
                checkMemberName(method.name(), "method name", signature.at());
                for (MethodModel.Parameter parameter : method.parameters()) {
                    checkMemberName(parameter.name(), "parameter", signature.at());
                    checkUsage(
                            parameter.type(),
                            Usage.SIGNATURE,
                            parameter.nullable(),
                            signature.at());
                }
                method.returnType()
                        .ifPresent(t -> checkUsage(t, Usage.SIGNATURE, false, signature.at()));
                if (method.isStatic() && !staticAllowed) {
                    diagnostics.error(
                            RuleCodes.STATIC_NOT_ALLOWED,
                            "'"
                                    + method.name()
                                    + "': behaviors are instance methods; static methods belong"
                                    + " to a domain service",
                            signature.at());
                }
                methods.add(method);
            } catch (InvalidSpecException exception) {
                diagnostics.error(exception.code(), exception.getMessage(), signature.at());
            }
        }
        return methods;
    }

    // ---- fields and types -----------------------------------------------------------------

    private List<FieldModel> fields(List<FieldSpec> specs, Usage usage) {
        List<FieldModel> fields = new ArrayList<>();
        for (FieldSpec field : specs) {
            field(field, usage).ifPresent(fields::add);
        }
        return fields;
    }

    private Optional<FieldModel> field(FieldSpec field, Usage usage) {
        checkMemberName(field.name(), "field", field.at());
        ParsedType parsed;
        try {
            parsed = types.parse(field.type());
        } catch (InvalidSpecException exception) {
            diagnostics.error(
                    exception.code(),
                    fieldPrefix(field.name()) + exception.getMessage(),
                    field.at());
            return Optional.empty();
        }
        checkUsage(parsed.type(), usage, parsed.nullable(), field.at());
        return Optional.of(
                new FieldModel(
                        field.name(),
                        parsed.type(),
                        parsed.nullable(),
                        constraints(field, parsed.type()),
                        field.sensitive()));
    }

    private Optional<TypeRef> returns(String text, Usage usage, SourceLocation at) {
        if (text == null) {
            return Optional.empty();
        }
        try {
            ParsedType parsed = types.parse(text);
            if (parsed.nullable()) {
                diagnostics.error(
                        RuleCodes.TYPE_NOT_ALLOWED,
                        "returns '" + text + "': return types cannot be nullable",
                        at);
            }
            checkUsage(parsed.type(), usage, false, at);
            return Optional.of(parsed.type());
        } catch (InvalidSpecException exception) {
            diagnostics.error(exception.code(), "returns: " + exception.getMessage(), at);
            return Optional.empty();
        }
    }

    private void checkUsage(TypeRef type, Usage usage, boolean nullable, SourceLocation at) {
        if (usage == Usage.IDENTITY && (nullable || type instanceof TypeRef.Collection)) {
            diagnostics.error(
                    RuleCodes.IDENTITY_TYPE,
                    "identity '" + type.javaName() + "' cannot be nullable or a collection",
                    at);
        }
        checkNested(type, usage, true, at);
    }

    private void checkNested(TypeRef type, Usage usage, boolean topLevel, SourceLocation at) {
        switch (type) {
            case TypeRef.Declared(String name, DeclaredKind kind)
                    when kind == DeclaredKind.AGGREGATE_ROOT && isFieldUsage(usage) ->
                    diagnostics.error(
                            RuleCodes.AGGREGATE_REFERENCE,
                            "aggregate root '"
                                    + name
                                    + "' cannot be a field type; reference it by its identity",
                            at);
            case TypeRef.PageRequest() when !(usage == Usage.QUERY_FIELD && topLevel) ->
                    diagnostics.error(
                            RuleCodes.TYPE_NOT_ALLOWED,
                            "Pageable is only allowed as a field of a queryModel",
                            at);
            case TypeRef.PageResult(TypeRef.PageKind kind, TypeRef element) -> {
                if (!(usage == Usage.QUERY_RETURNS && topLevel)) {
                    diagnostics.error(
                            RuleCodes.TYPE_NOT_ALLOWED,
                            kind.javaName() + " is only allowed as the returns of a queryModel",
                            at);
                }
                checkNested(element, usage, false, at);
            }
            case TypeRef.Collection(var _, TypeRef element) ->
                    checkNested(element, usage, false, at);
            default -> {
                // scalars, external types and the other declared types are allowed everywhere
            }
        }
    }

    private static boolean isFieldUsage(Usage usage) {
        return usage == Usage.DOMAIN_FIELD
                || usage == Usage.IDENTITY
                || usage == Usage.COMMAND_FIELD
                || usage == Usage.QUERY_FIELD;
    }

    private Constraints constraints(FieldSpec field, TypeRef type) {
        String prefix = fieldPrefix(field.name());
        checkConstraintTypes(field, type, prefix);
        checkConstraintRanges(field, prefix);
        checkPattern(field, prefix);
        return new Constraints(
                field.notBlank(),
                optional(field.min()),
                optional(field.max()),
                optional(field.sizeMin()),
                optional(field.sizeMax()),
                Optional.ofNullable(field.pattern()));
    }

    private static String fieldPrefix(String name) {
        return "field '" + name + "': ";
    }

    /** Each constraint is used on a type it applies to ({@code constraint-type}). */
    private void checkConstraintTypes(FieldSpec field, TypeRef type, String prefix) {
        boolean isString = type.is(ScalarType.STRING);
        boolean isNumeric = type instanceof TypeRef.Scalar(var s) && s.isNumeric();
        boolean isSized = isString || type instanceof TypeRef.Collection;
        if (field.notBlank() && !isString) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_TYPE,
                    prefix + "notBlank applies to String only",
                    field.at());
        }
        if (field.pattern() != null && !isString) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_TYPE,
                    prefix + "pattern applies to String only",
                    field.at());
        }
        if ((field.min() != null || field.max() != null) && !isNumeric) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_TYPE,
                    prefix + "min and max apply to int, long and BigDecimal only",
                    field.at());
        }
        if (field.hasSize() && !isSized) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_TYPE,
                    prefix + "size applies to String, List and Set only",
                    field.at());
        }
    }

    /** Lower bounds are not greater than upper bounds ({@code constraint-range}). */
    private void checkConstraintRanges(FieldSpec field, String prefix) {
        if (field.min() != null && field.max() != null && field.min() > field.max()) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_RANGE,
                    prefix + "min " + field.min() + " is greater than max " + field.max(),
                    field.at());
        }
        if (field.sizeMin() != null
                && field.sizeMax() != null
                && field.sizeMin() > field.sizeMax()) {
            diagnostics.error(
                    RuleCodes.CONSTRAINT_RANGE,
                    prefix
                            + "size.min "
                            + field.sizeMin()
                            + " is greater than size.max "
                            + field.sizeMax(),
                    field.at());
        }
    }

    /** {@code pattern} compiles as a Java regular expression ({@code constraint-pattern}). */
    private void checkPattern(FieldSpec field, String prefix) {
        if (field.pattern() != null) {
            try {
                Pattern.compile(field.pattern());
            } catch (PatternSyntaxException exception) {
                diagnostics.error(
                        RuleCodes.CONSTRAINT_PATTERN,
                        prefix
                                + "pattern is not a valid regular expression: "
                                + exception.getDescription(),
                        field.at());
            }
        }
    }

    private static OptionalLong optional(Long value) {
        return value == null ? OptionalLong.empty() : OptionalLong.of(value);
    }

    // ---- application ----------------------------------------------------------------------

    private OperationModel operation(
            OperationSpec operation,
            OperationModel.Kind kind,
            Optional<AggregateRootModel> aggregateRoot) {
        checkTypeName(operation.name(), operation.at());
        if (operation.name().endsWith(kind.suffix())) {
            diagnostics.error(
                    RuleCodes.REDUNDANT_SUFFIX,
                    "'"
                            + operation.name()
                            + "' would generate "
                            + operation.name()
                            + kind.suffix()
                            + "; drop the '"
                            + kind.suffix()
                            + "' suffix",
                    operation.at());
        }
        boolean command = kind == OperationModel.Kind.COMMAND;
        List<FieldModel> fields =
                fields(operation.fields(), command ? Usage.COMMAND_FIELD : Usage.QUERY_FIELD);
        Optional<TypeRef> returns =
                returns(
                        operation.returns(),
                        command ? Usage.COMMAND_RETURNS : Usage.QUERY_RETURNS,
                        operation.at());
        Optional<CrudOperation> crud =
                Optional.ofNullable(operation.crud()).map(CrudOperation::fromKeyword);
        List<String> exceptions = new ArrayList<>();
        for (String name : operation.throwsNames()) {
            if (name.endsWith(OperationModel.EXCEPTION_SUFFIX)) {
                diagnostics.error(
                        RuleCodes.REDUNDANT_SUFFIX,
                        "throws '"
                                + name
                                + "' would generate "
                                + name
                                + "Exception; drop the 'Exception' suffix",
                        operation.at());
            }
            exceptions.add(OperationModel.exceptionClass(name));
        }
        if (crud.isPresent() && crud.get().loadsById() && aggregateRoot.isPresent()) {
            String notFound = aggregateRoot.get().notFoundException();
            if (!exceptions.contains(notFound)) {
                exceptions.add(notFound);
            }
        }
        return new OperationModel(kind, operation.name(), fields, returns, crud, exceptions);
    }

    /** Every exception class of the module, in order of first appearance. */
    private static List<String> exceptions(
            ModuleSpec spec, Optional<AggregateRootModel> aggregateRoot) {
        Set<String> exceptions = new LinkedHashSet<>();
        List<OperationSpec> operations = new ArrayList<>(spec.commands());
        operations.addAll(spec.queryModels());
        for (OperationSpec operation : operations) {
            operation
                    .throwsNames()
                    .forEach(name -> exceptions.add(OperationModel.exceptionClass(name)));
            boolean loadsById =
                    operation.crud() != null
                            && CrudOperation.fromKeyword(operation.crud()).loadsById();
            if (loadsById && aggregateRoot.isPresent()) {
                exceptions.add(aggregateRoot.get().notFoundException());
            }
        }
        return List.copyOf(exceptions);
    }

    // ---- secondary ports ------------------------------------------------------------------

    private SecondaryPortModel secondaryPort(SecondaryPortSpec port) {
        checkTypeName(port.name(), port.at());
        List<FinderModel> finders = new ArrayList<>();
        for (FinderSpec finder : port.finders()) {
            FinderResult result = FinderResult.valueOf(finder.returns().toUpperCase(Locale.ROOT));
            finders.add(new FinderModel(finder.name(), finder.by(), result));
        }
        return new SecondaryPortModel(
                port.name(),
                port.aggregate(),
                Optional.ofNullable(port.kit()),
                Optional.ofNullable(port.table()),
                port.versionColumn() != null
                        ? port.versionColumn()
                        : SecondaryPortModel.DEFAULT_VERSION_COLUMN,
                finders,
                port.at());
    }

    // ---- primary adapters ----------------------------------------------------------------

    private PrimaryAdapterModel primaryAdapter(PrimaryAdapterSpec adapter) {
        checkTypeName(adapter.name(), adapter.at());
        List<EndpointModel> endpoints = new ArrayList<>();
        for (EndpointSpec endpoint : adapter.endpoints()) {
            endpoints.add(
                    new EndpointModel(
                            HttpMethod.valueOf(endpoint.method()),
                            endpoint.path(),
                            endpoint.handles(),
                            endpoint.status() != null ? endpoint.status() : DEFAULT_STATUS,
                            Access.fromKeyword(endpoint.access()),
                            endpoint.at()));
        }
        Map<String, Integer> errors = new LinkedHashMap<>();
        adapter.errors()
                .forEach(e -> errors.put(OperationModel.exceptionClass(e.name()), e.status()));
        return new PrimaryAdapterModel(
                adapter.name(),
                adapter.kit(),
                Optional.ofNullable(adapter.path()),
                endpoints,
                errors,
                customRecords(adapter.requests()),
                customRecords(adapter.responses()),
                adapter.at());
    }

    private static List<CustomRecordModel> customRecords(List<CustomRecordSpec> specs) {
        return specs.stream()
                .map(s -> new CustomRecordModel(s.name(), s.source(), s.fields(), s.at()))
                .toList();
    }

    private static String capitalize(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
