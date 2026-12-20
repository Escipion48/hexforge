package io.github.escipion48.hexforge.model;

import java.util.List;

/** A {@code @ValueObject}: a record with fields or an enum with constants. */
public sealed interface ValueObjectModel {

    String name();

    /** Record value object. */
    record RecordType(String name, List<FieldModel> fields) implements ValueObjectModel {
        public RecordType {
            fields = List.copyOf(fields);
        }
    }

    /** Enum value object. */
    record EnumType(String name, List<String> values) implements ValueObjectModel {
        public EnumType {
            values = List.copyOf(values);
        }
    }
}
