package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.DeleteProductUseCase;
import com.example.app.catalog.application.port.in.command.DeleteProductCommand;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;
import com.example.app.catalog.domain.ProductNotFoundException;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class DeleteProductService implements DeleteProductUseCase {
    private final ProductPort productPort;

    public DeleteProductService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @CommandHandler
    @Override
    public Void execute(DeleteProductCommand input) {
        Product product =
                productPort
                        .findById(input.id())
                        .orElseThrow(() -> new ProductNotFoundException(input.id()));
        productPort.delete(input.id());
        return null;
    }
}
