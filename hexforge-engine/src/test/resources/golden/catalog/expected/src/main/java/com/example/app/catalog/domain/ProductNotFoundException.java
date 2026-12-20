package com.example.app.catalog.domain;

import java.util.UUID;

/** No Product exists with the given id. */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(UUID id) {
        super("Product " + id + " not found");
    }
}
