package io.github.escipion48.hexforge.dsl;

import static io.github.escipion48.hexforge.dsl.YamlDocument.child;

import io.github.escipion48.hexforge.model.spec.CustomRecordSpec;
import io.github.escipion48.hexforge.model.spec.DomainEventSpec;
import io.github.escipion48.hexforge.model.spec.EndpointSpec;
import io.github.escipion48.hexforge.model.spec.ErrorStatusSpec;
import io.github.escipion48.hexforge.model.spec.FieldSpec;
import io.github.escipion48.hexforge.model.spec.FinderSpec;
import io.github.escipion48.hexforge.model.spec.ModuleSpec;
import io.github.escipion48.hexforge.model.spec.OperationSpec;
import io.github.escipion48.hexforge.model.spec.PrimaryAdapterSpec;
import io.github.escipion48.hexforge.model.spec.SecondaryPortSpec;
import io.github.escipion48.hexforge.model.spec.ServiceSpec;
import io.github.escipion48.hexforge.model.spec.SignatureSpec;
import io.github.escipion48.hexforge.model.spec.TypeSpec;
import io.github.escipion48.hexforge.model.spec.ValueObjectSpec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import tools.jackson.databind.JsonNode;

/**
 * Maps a schema-valid {@link YamlDocument} to a {@link ModuleSpec}. Structure is guaranteed by the
 * schema, so this class only copies values and their positions.
 */
final class ModuleSpecReader {

    private final YamlDocument document;

    private ModuleSpecReader(YamlDocument document) {
        this.document = document;
    }

    static ModuleSpec read(YamlDocument document) {
        return new ModuleSpecReader(document).module();
    }

    private ModuleSpec module() {
        JsonNode root = document.root();
        return new ModuleSpec(
                root.path("module").asString(),
                text(root.get("displayName")),
                named("/valueObject", this::valueObject),
                named("/aggregateRoot", (name, ptr) -> type(name, ptr, true)),
                named("/entity", (name, ptr) -> type(name, ptr, false)),
                named("/service", this::service),
                named("/domainEvent", this::domainEvent),
                named("/command", this::operation),
                named("/queryModel", this::operation),
                named("/secondaryPort", this::secondaryPort),
                named("/primaryAdapter", this::primaryAdapter),
                document.at(""));
    }

    private ValueObjectSpec valueObject(String name, String pointer) {
        JsonNode node = node(pointer);
        List<String> values = new ArrayList<>();
        node.path("values").forEach(value -> values.add(value.asString()));
        return new ValueObjectSpec(name, values, fields(pointer), document.at(pointer));
    }

    private TypeSpec type(String name, String pointer, boolean aggregateRoot) {
        JsonNode node = node(pointer);
        Map.Entry<String, JsonNode> identity = node.path("identity").properties().iterator().next();
        String identityPointer = child(child(pointer, "identity"), identity.getKey());
        return new TypeSpec(
                name,
                FieldSpec.of(
                        identity.getKey(),
                        identity.getValue().asString(),
                        document.at(identityPointer)),
                aggregateRoot && node.path("version").asBoolean(false),
                fields(pointer),
                signatures(child(pointer, "behaviors")),
                document.at(pointer));
    }

    private ServiceSpec service(String name, String pointer) {
        return new ServiceSpec(name, signatures(child(pointer, "methods")), document.at(pointer));
    }

    private DomainEventSpec domainEvent(String name, String pointer) {
        return new DomainEventSpec(
                name,
                fields(pointer),
                node(pointer).path("exposed").asBoolean(false),
                document.at(pointer));
    }

    private OperationSpec operation(String name, String pointer) {
        JsonNode node = node(pointer);
        List<String> throwsNames = new ArrayList<>();
        node.path("throws").forEach(value -> throwsNames.add(value.asString()));
        return new OperationSpec(
                name,
                fields(pointer),
                text(node.get("returns")),
                text(node.get("crud")),
                throwsNames,
                document.at(pointer));
    }

    private SecondaryPortSpec secondaryPort(String name, String pointer) {
        JsonNode node = node(pointer);
        JsonNode persistence = node.path("persistence");
        String findersPointer = child(child(pointer, "persistence"), "finders");
        List<FinderSpec> finders = new ArrayList<>();
        for (Map.Entry<String, JsonNode> finder : persistence.path("finders").properties()) {
            List<String> by = new ArrayList<>();
            finder.getValue().path("by").forEach(value -> by.add(value.asString()));
            finders.add(
                    new FinderSpec(
                            finder.getKey(),
                            by,
                            finder.getValue().path("returns").asString(),
                            document.at(child(findersPointer, finder.getKey()))));
        }
        return new SecondaryPortSpec(
                name,
                node.path("aggregate").asString(),
                text(node.get("kit")),
                text(persistence.get("table")),
                text(persistence.get("versionColumn")),
                finders,
                document.at(pointer));
    }

    private PrimaryAdapterSpec primaryAdapter(String name, String pointer) {
        JsonNode node = node(pointer);
        List<EndpointSpec> endpoints = new ArrayList<>();
        JsonNode items = node.path("endpoints");
        for (int i = 0; i < items.size(); i++) {
            JsonNode endpoint = items.get(i);
            JsonNode status = endpoint.get("status");
            endpoints.add(
                    new EndpointSpec(
                            endpoint.path("method").asString(),
                            endpoint.path("path").asString(),
                            endpoint.path("handles").asString(),
                            status == null ? null : status.asInt(),
                            endpoint.path("access").asString(),
                            document.at(child(child(pointer, "endpoints"), i))));
        }
        return new PrimaryAdapterSpec(
                name,
                node.path("kit").asString(),
                text(node.get("path")),
                endpoints,
                errors(child(pointer, "errors")),
                customRecords(child(pointer, "requests"), "for"),
                customRecords(child(pointer, "responses"), "from"),
                document.at(pointer));
    }

    private List<ErrorStatusSpec> errors(String pointer) {
        List<ErrorStatusSpec> errors = new ArrayList<>();
        for (Map.Entry<String, JsonNode> entry : node(pointer).properties()) {
            errors.add(
                    new ErrorStatusSpec(
                            entry.getKey(),
                            entry.getValue().asInt(),
                            document.at(child(pointer, entry.getKey()))));
        }
        return errors;
    }

    /** {@code requests} or {@code responses}: {@code Name: { <sourceKey>: X, fields: [...] }}. */
    private List<CustomRecordSpec> customRecords(String pointer, String sourceKey) {
        List<CustomRecordSpec> records = new ArrayList<>();
        for (Map.Entry<String, JsonNode> entry : node(pointer).properties()) {
            List<String> fields = new ArrayList<>();
            entry.getValue().path("fields").forEach(f -> fields.add(f.asString()));
            records.add(
                    new CustomRecordSpec(
                            entry.getKey(),
                            entry.getValue().path(sourceKey).asString(),
                            fields,
                            document.at(child(pointer, entry.getKey()))));
        }
        return records;
    }

    private List<FieldSpec> fields(String ownerPointer) {
        String pointer = child(ownerPointer, "fields");
        List<FieldSpec> fields = new ArrayList<>();
        for (Map.Entry<String, JsonNode> entry : node(pointer).properties()) {
            JsonNode value = entry.getValue();
            var at = document.at(child(pointer, entry.getKey()));
            if (value.isString()) {
                fields.add(FieldSpec.of(entry.getKey(), value.asString(), at));
            } else {
                JsonNode size = value.path("size");
                fields.add(
                        new FieldSpec(
                                entry.getKey(),
                                value.path("type").asString(),
                                value.path("notBlank").asBoolean(false),
                                number(value.get("min")),
                                number(value.get("max")),
                                number(size.get("min")),
                                number(size.get("max")),
                                text(value.get("pattern")),
                                value.path("sensitive").asBoolean(false),
                                at));
            }
        }
        return fields;
    }

    private List<SignatureSpec> signatures(String pointer) {
        List<SignatureSpec> signatures = new ArrayList<>();
        JsonNode items = node(pointer);
        for (int i = 0; i < items.size(); i++) {
            signatures.add(
                    new SignatureSpec(items.get(i).asString(), document.at(child(pointer, i))));
        }
        return signatures;
    }

    private <T> List<T> named(String pointer, BiFunction<String, String, T> reader) {
        List<T> result = new ArrayList<>();
        for (Map.Entry<String, JsonNode> entry : node(pointer).properties()) {
            String name = entry.getKey();
            result.add(reader.apply(name, child(pointer, name)));
        }
        return result;
    }

    private JsonNode node(String pointer) {
        return document.root().at(pointer);
    }

    private static String text(JsonNode node) {
        return node == null || node.isNull() ? null : node.asString();
    }

    private static Long number(JsonNode node) {
        return node == null || node.isNull() ? null : node.asLong();
    }
}
