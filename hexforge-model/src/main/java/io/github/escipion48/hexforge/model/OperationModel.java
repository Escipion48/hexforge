package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A command or query: the input record, its use case and its service.
 *
 * @param returns empty for {@code Void}
 * @param crud empty when the service body is left for TDD
 * @param exceptions exception class names the use case documents
 */
public record OperationModel(
        Kind kind,
        String name,
        List<FieldModel> fields,
        Optional<TypeRef> returns,
        Optional<CrudOperation> crud,
        List<String> exceptions) {

    public OperationModel {
        Objects.requireNonNull(kind, "kind should not be null");
        Objects.requireNonNull(name, "name should not be null");
        fields = List.copyOf(fields);
        Objects.requireNonNull(returns, "returns should not be null");
        Objects.requireNonNull(crud, "crud should not be null");
        exceptions = List.copyOf(exceptions);
    }

    /** Suffix of every domain exception class. */
    public static final String EXCEPTION_SUFFIX = "Exception";

    /**
     * Class of an exception declared in {@code throws} or {@code errors}: {@code X} is {@code
     * XException}.
     */
    public static String exceptionClass(String declaredName) {
        return declaredName + EXCEPTION_SUFFIX;
    }

    /** {@code CreateUserCommand} or {@code GetUserByIdQuery}. */
    public String inputClass() {
        return name + kind.suffix();
    }

    public String useCaseClass() {
        return name + "UseCase";
    }

    public String serviceClass() {
        return name + "Service";
    }

    public Optional<FieldModel> field(String fieldName) {
        return fields.stream().filter(f -> f.name().equals(fieldName)).findFirst();
    }

    /** Command ({@code @Command}) or query ({@code @QueryModel}). */
    public enum Kind {
        COMMAND("Command"),
        QUERY("Query");

        private final String suffix;

        Kind(String suffix) {
            this.suffix = suffix;
        }

        public String suffix() {
            return suffix;
        }
    }
}
