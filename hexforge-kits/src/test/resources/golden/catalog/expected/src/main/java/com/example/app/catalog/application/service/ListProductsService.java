package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.ListProductsUseCase;
import com.example.app.catalog.application.port.in.query.ListProductsQuery;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;
import com.example.app.common.PagedResponse;

import org.springframework.stereotype.Service;

@Service
public class ListProductsService implements ListProductsUseCase {
    private final ProductPort productPort;

    public ListProductsService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @Override
    public PagedResponse<Product> execute(ListProductsQuery input) {
        return productPort.findAll(input.pageable());
    }
}
