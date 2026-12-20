package io.github.escipion48.hexforge.model;

/** A resolved type expression. */
public sealed interface TypeRef
        permits TypeRef.Scalar,
                TypeRef.Declared,
                TypeRef.External,
                TypeRef.Collection,
                TypeRef.PageRequest,
                TypeRef.PageResult {

    /** Java source text of the type as used in generated code, e.g. {@code List<Long>}. */
    String javaName();

    /** Whether this is the given scalar type. */
    default boolean is(ScalarType scalar) {
        return this instanceof Scalar(ScalarType type) && type == scalar;
    }

    /** Built-in scalar type. */
    record Scalar(ScalarType type) implements TypeRef {
        @Override
        public String javaName() {
            return type.javaName();
        }
    }

    /** Type declared in this module. */
    record Declared(String name, DeclaredKind kind) implements TypeRef {
        @Override
        public String javaName() {
            return name;
        }
    }

    /** Type of another module or library, written {@code ext:<qualified.Name>}. */
    record External(String qualifiedName) implements TypeRef {
        public String simpleName() {
            return qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1);
        }

        @Override
        public String javaName() {
            return simpleName();
        }
    }

    /** {@code List<T>} or {@code Set<T>}. Primitive elements are boxed. */
    record Collection(CollectionKind kind, TypeRef element) implements TypeRef {
        @Override
        public String javaName() {
            return kind.javaName() + "<" + boxed(element) + ">";
        }
    }

    /** The project's {@code common.Pageable} (page and size), input of list and slice queries. */
    record PageRequest() implements TypeRef {
        @Override
        public String javaName() {
            return "Pageable";
        }
    }

    /** The project's {@code common.PagedResponse<T>} or {@code common.SliceResponse<T>}. */
    record PageResult(PageKind kind, TypeRef element) implements TypeRef {
        @Override
        public String javaName() {
            return kind.javaName() + "<" + boxed(element) + ">";
        }
    }

    private static String boxed(TypeRef type) {
        return type instanceof Scalar(ScalarType scalar) ? scalar.boxedName() : type.javaName();
    }

    /** Kind of a {@link Declared} type. */
    enum DeclaredKind {
        VALUE_OBJECT,
        ENUM,
        AGGREGATE_ROOT,
        ENTITY,
        DOMAIN_EVENT
    }

    /** Kind of a {@link Collection}. */
    enum CollectionKind {
        LIST("List"),
        SET("Set");

        private final String javaName;

        CollectionKind(String javaName) {
            this.javaName = javaName;
        }

        public String javaName() {
            return javaName;
        }
    }

    /**
     * Kind of a {@link PageResult}: with total count ({@code PAGED}) or without ({@code SLICE}).
     */
    enum PageKind {
        PAGED("PagedResponse"),
        SLICE("SliceResponse");

        private final String javaName;

        PageKind(String javaName) {
            this.javaName = javaName;
        }

        public String javaName() {
            return javaName;
        }
    }
}
