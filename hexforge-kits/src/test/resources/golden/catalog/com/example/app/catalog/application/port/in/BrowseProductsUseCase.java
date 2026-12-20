package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.query.BrowseProductsQuery;
import com.example.app.catalog.domain.Product;
import com.example.app.common.SliceResponse;
import com.example.app.common.UseCase;

/** Executes {@link BrowseProductsQuery}. */
public interface BrowseProductsUseCase
        extends UseCase<BrowseProductsQuery, SliceResponse<Product>> {}
