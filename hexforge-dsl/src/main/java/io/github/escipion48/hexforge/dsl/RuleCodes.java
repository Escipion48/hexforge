package io.github.escipion48.hexforge.dsl;

import java.util.List;

/** Stable codes of the language rules (docs/DSL.md, "Validation rules"). */
public final class RuleCodes {

    public static final String YAML_SYNTAX = "yaml-syntax";
    public static final String SCHEMA = "schema";
    public static final String RESERVED_WORD = "reserved-word";
    public static final String MULTIPLE_AGGREGATES = "multiple-aggregates";
    public static final String DUPLICATE_MEMBER = "duplicate-member";
    public static final String STATIC_NOT_ALLOWED = "static-not-allowed";
    public static final String SIGNATURE_SYNTAX = "signature-syntax";
    public static final String TYPE_SYNTAX = "type-syntax";
    public static final String UNKNOWN_TYPE = "unknown-type";
    public static final String IDENTITY_TYPE = "identity-type";
    public static final String AGGREGATE_REFERENCE = "aggregate-reference";
    public static final String TYPE_NOT_ALLOWED = "type-not-allowed";
    public static final String CONSTRAINT_TYPE = "constraint-type";
    public static final String CONSTRAINT_RANGE = "constraint-range";
    public static final String CONSTRAINT_PATTERN = "constraint-pattern";
    public static final String REDUNDANT_SUFFIX = "redundant-suffix";
    public static final String UNKNOWN_AGGREGATE = "unknown-aggregate";
    public static final String UNKNOWN_FINDER_FIELD = "unknown-finder-field";
    public static final String FINDER_RETURNS = "finder-returns";
    public static final String CRUD_REQUIRES_PORT = "crud-requires-port";
    public static final String CRUD_REQUIRES_VERSION = "crud-requires-version";
    public static final String CRUD_SHAPE = "crud-shape";
    public static final String UNKNOWN_HANDLES = "unknown-handles";
    public static final String PATH_VARIABLE = "path-variable";
    public static final String ENDPOINT_DUPLICATE = "endpoint-duplicate";
    public static final String OWNER_REQUIRES_REQUESTER = "owner-requires-requester";
    public static final String REQUESTER_TYPE = "requester-type";
    public static final String NAME_COLLISION = "name-collision";
    public static final String VALUE_OBJECT_CYCLE = "value-object-cycle";
    public static final String UNKNOWN_EXCEPTION = "unknown-exception";
    public static final String UNKNOWN_OPERATION = "unknown-operation";
    public static final String UNKNOWN_FIELD = "unknown-field";

    /** Every code, in the order of the DSL.md table. */
    public static final List<String> ALL =
            List.of(
                    YAML_SYNTAX,
                    SCHEMA,
                    RESERVED_WORD,
                    MULTIPLE_AGGREGATES,
                    DUPLICATE_MEMBER,
                    STATIC_NOT_ALLOWED,
                    SIGNATURE_SYNTAX,
                    TYPE_SYNTAX,
                    UNKNOWN_TYPE,
                    IDENTITY_TYPE,
                    AGGREGATE_REFERENCE,
                    TYPE_NOT_ALLOWED,
                    CONSTRAINT_TYPE,
                    CONSTRAINT_RANGE,
                    CONSTRAINT_PATTERN,
                    REDUNDANT_SUFFIX,
                    UNKNOWN_AGGREGATE,
                    UNKNOWN_FINDER_FIELD,
                    FINDER_RETURNS,
                    CRUD_REQUIRES_PORT,
                    CRUD_REQUIRES_VERSION,
                    CRUD_SHAPE,
                    UNKNOWN_HANDLES,
                    PATH_VARIABLE,
                    ENDPOINT_DUPLICATE,
                    OWNER_REQUIRES_REQUESTER,
                    REQUESTER_TYPE,
                    NAME_COLLISION,
                    VALUE_OBJECT_CYCLE,
                    UNKNOWN_EXCEPTION,
                    UNKNOWN_OPERATION,
                    UNKNOWN_FIELD);

    private RuleCodes() {}
}
