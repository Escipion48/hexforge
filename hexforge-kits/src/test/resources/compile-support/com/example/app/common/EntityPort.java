package com.example.app.common;

import java.util.Optional;

public interface EntityPort<T, K> {
    void save(T aggregate);

    Optional<T> findById(K id);
}
