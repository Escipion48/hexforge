package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A whole {@code *.hexforge.yaml} file. {@code displayName} is null when absent. */
public record ModuleSpec(
        String module,
        String displayName,
        List<ValueObjectSpec> valueObjects,
        List<TypeSpec> aggregateRoots,
        List<TypeSpec> entities,
        List<ServiceSpec> services,
        List<DomainEventSpec> domainEvents,
        List<OperationSpec> commands,
        List<OperationSpec> queryModels,
        List<SecondaryPortSpec> secondaryPorts,
        List<PrimaryAdapterSpec> primaryAdapters,
        SourceLocation at) {

    public ModuleSpec {
        valueObjects = List.copyOf(valueObjects);
        aggregateRoots = List.copyOf(aggregateRoots);
        entities = List.copyOf(entities);
        services = List.copyOf(services);
        domainEvents = List.copyOf(domainEvents);
        commands = List.copyOf(commands);
        queryModels = List.copyOf(queryModels);
        secondaryPorts = List.copyOf(secondaryPorts);
        primaryAdapters = List.copyOf(primaryAdapters);
    }
}
