package com.example.app.catalog.domain;

import java.io.Serial;
import java.util.UUID;

/** No Product exists with the given id. */
public class ProductNotFoundException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    public ProductNotFoundException(UUID id) {
        super("Product " + id + " not found");
    }
}
