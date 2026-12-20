package com.example.app.common;

public interface SlicedPort<T> {
    SliceResponse<T> findSlice(Pageable pageable);
}
