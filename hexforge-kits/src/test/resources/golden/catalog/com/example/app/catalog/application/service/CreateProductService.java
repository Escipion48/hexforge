package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.CreateProductUseCase;
import com.example.app.catalog.application.port.in.command.CreateProductCommand;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateProductService implements CreateProductUseCase {
    private final ProductPort productPort;

    public CreateProductService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @CommandHandler
    @Override
    public UUID execute(CreateProductCommand input) {
        Product product =
                Product.create(input.name(), input.description(), input.price(), input.status());
        productPort.save(product);
        return product.getId();
    }
}
