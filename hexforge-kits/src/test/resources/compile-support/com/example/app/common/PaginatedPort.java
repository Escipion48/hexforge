package com.example.app.common;

public interface PaginatedPort<T> {
    PagedResponse<T> findAll(Pageable pageable);
}
