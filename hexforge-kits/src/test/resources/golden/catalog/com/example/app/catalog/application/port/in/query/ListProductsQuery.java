package com.example.app.catalog.application.port.in.query;

import com.example.app.common.Pageable;

import org.jmolecules.architecture.cqrs.QueryModel;

import java.util.Objects;

@QueryModel
public record ListProductsQuery(Pageable pageable) {
    public ListProductsQuery {
        Objects.requireNonNull(pageable, "pageable should not be null");
    }
}
