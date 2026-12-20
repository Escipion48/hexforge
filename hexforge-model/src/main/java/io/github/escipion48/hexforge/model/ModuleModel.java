package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A resolved, validated module: every type is resolved, every reference exists and defaults are
 * applied. Lists keep the order of the source file.
 *
 * @param exceptions domain exception class names: {@code throws} entries plus {@code
 *     <Aggregate>NotFoundException} when a CRUD operation loads by id
 */
public record ModuleModel(
        String name,
        String displayName,
        List<ValueObjectModel> valueObjects,
        Optional<AggregateRootModel> aggregateRoot,
        List<EntityModel> entities,
        List<DomainServiceModel> services,
        List<DomainEventModel> domainEvents,
        List<OperationModel> commands,
        List<OperationModel> queries,
        List<SecondaryPortModel> secondaryPorts,
        List<PrimaryAdapterModel> primaryAdapters,
        List<String> exceptions) {

    public ModuleModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(displayName, "displayName should not be null");
        valueObjects = List.copyOf(valueObjects);
        Objects.requireNonNull(aggregateRoot, "aggregateRoot should not be null");
        entities = List.copyOf(entities);
        services = List.copyOf(services);
        domainEvents = List.copyOf(domainEvents);
        commands = List.copyOf(commands);
        queries = List.copyOf(queries);
        secondaryPorts = List.copyOf(secondaryPorts);
        primaryAdapters = List.copyOf(primaryAdapters);
        exceptions = List.copyOf(exceptions);
    }
}
