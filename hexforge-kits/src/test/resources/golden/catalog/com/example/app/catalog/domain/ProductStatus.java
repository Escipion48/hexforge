package com.example.app.catalog.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public enum ProductStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
