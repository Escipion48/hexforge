package com.example.app.catalog.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.Objects;
import java.util.UUID;

@AggregateRoot
public class Product {
    @Identity private final UUID id;
    private final Long version;
    private String name;
    private String description;
    private Money price;
    private ProductStatus status;

    private Product(
            UUID id,
            Long version,
            String name,
            String description,
            Money price,
            ProductStatus status) {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(price, "price should not be null");
        Objects.requireNonNull(status, "status should not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name should not be blank");
        }
        if (name.length() > 120) {
            throw new IllegalArgumentException("name size should be at most 120");
        }

        this.id = id;
        this.version = version;
        this.name = name;
        this.description = description;
        this.price = price;
        this.status = status;
    }

    /** Creates a new Product. */
    public static Product create(
            String name, String description, Money price, ProductStatus status) {
        return new Product(UUID.randomUUID(), null, name, description, price, status);
    }

    /** Rebuilds a Product from storage. */
    public static Product reconstitute(
            UUID id,
            Long version,
            String name,
            String description,
            Money price,
            ProductStatus status) {
        return new Product(id, version, name, description, price, status);
    }

    /** Replaces the given fields, with the same checks as on creation. */
    public void update(String name, String description, Money price) {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(price, "price should not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name should not be blank");
        }
        if (name.length() > 120) {
            throw new IllegalArgumentException("name size should be at most 120");
        }

        this.name = name;
        this.description = description;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public Long getVersion() {
        return version;
    }
}
