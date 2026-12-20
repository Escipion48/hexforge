package io.github.escipion48.hexforge.model;

import java.util.List;

/** A jMolecules {@code @Service} in the domain layer. */
public record DomainServiceModel(String name, List<MethodModel> methods) {

    public DomainServiceModel {
        methods = List.copyOf(methods);
    }
}
