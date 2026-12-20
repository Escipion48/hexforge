package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.GetProductByIdUseCase;
import com.example.app.catalog.application.port.in.query.GetProductByIdQuery;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;
import com.example.app.catalog.domain.ProductNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class GetProductByIdService implements GetProductByIdUseCase {
    private final ProductPort productPort;

    public GetProductByIdService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @Override
    public Product execute(GetProductByIdQuery input) {
        return productPort
                .findById(input.id())
                .orElseThrow(() -> new ProductNotFoundException(input.id()));
    }
}
