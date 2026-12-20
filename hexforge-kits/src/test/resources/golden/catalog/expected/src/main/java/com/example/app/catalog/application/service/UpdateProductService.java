package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.UpdateProductUseCase;
import com.example.app.catalog.application.port.in.command.UpdateProductCommand;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;
import com.example.app.catalog.domain.ProductNotFoundException;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class UpdateProductService implements UpdateProductUseCase {
    private final ProductPort productPort;

    public UpdateProductService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @CommandHandler
    @Override
    public Void execute(UpdateProductCommand input) {
        Product product =
                productPort
                        .findById(input.id())
                        .orElseThrow(() -> new ProductNotFoundException(input.id()));
        product.update(input.name(), input.description(), input.price());
        productPort.save(product);
        return null;
    }
}
