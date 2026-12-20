package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.query.GetProductByIdQuery;
import com.example.app.catalog.domain.Product;
import com.example.app.catalog.domain.ProductNotFoundException;
import com.example.app.common.UseCase;

/**
 * Executes {@link GetProductByIdQuery}.
 *
 * <p>Can fail with {@link ProductNotFoundException}.
 */
public interface GetProductByIdUseCase extends UseCase<GetProductByIdQuery, Product> {}
