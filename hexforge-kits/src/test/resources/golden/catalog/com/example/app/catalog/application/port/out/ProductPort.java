package com.example.app.catalog.application.port.out;

import com.example.app.catalog.domain.Product;
import com.example.app.catalog.domain.ProductStatus;
import com.example.app.common.DeletePort;
import com.example.app.common.EntityPort;
import com.example.app.common.PaginatedPort;
import com.example.app.common.SlicedPort;

import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.UUID;

@SecondaryPort
public interface ProductPort
        extends EntityPort<Product, UUID>,
                DeletePort<UUID>,
                PaginatedPort<Product>,
                SlicedPort<Product> {
    List<Product> findAllByStatus(ProductStatus status);

    boolean existsByName(String name);
}
