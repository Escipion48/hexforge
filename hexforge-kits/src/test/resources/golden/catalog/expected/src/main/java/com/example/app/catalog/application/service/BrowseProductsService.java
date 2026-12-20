package com.example.app.catalog.application.service;

import com.example.app.catalog.application.port.in.BrowseProductsUseCase;
import com.example.app.catalog.application.port.in.query.BrowseProductsQuery;
import com.example.app.catalog.application.port.out.ProductPort;
import com.example.app.catalog.domain.Product;
import com.example.app.common.SliceResponse;

import org.springframework.stereotype.Service;

@Service
public class BrowseProductsService implements BrowseProductsUseCase {
    private final ProductPort productPort;

    public BrowseProductsService(ProductPort productPort) {
        this.productPort = productPort;
    }

    @Override
    public SliceResponse<Product> execute(BrowseProductsQuery input) {
        return productPort.findSlice(input.pageable());
    }
}
