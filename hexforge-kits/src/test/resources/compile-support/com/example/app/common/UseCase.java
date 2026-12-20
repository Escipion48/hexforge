package com.example.app.common;

public interface UseCase<I, O> {
    O execute(I input);
}
