package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.query.ListProductsQuery;
import com.example.app.catalog.domain.Product;
import com.example.app.common.PagedResponse;
import com.example.app.common.UseCase;

/** Executes {@link ListProductsQuery}. */
public interface ListProductsUseCase extends UseCase<ListProductsQuery, PagedResponse<Product>> {}
