package com.example.app.catalog.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

@ValueObject
public record Money(BigDecimal amount, String currency) {
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^[A-Z]{3}$");

    public Money {
        Objects.requireNonNull(amount, "amount should not be null");
        Objects.requireNonNull(currency, "currency should not be null");
        if (amount.compareTo(BigDecimal.valueOf(0)) < 0) {
            throw new IllegalArgumentException("amount should be at least 0");
        }
        if (!CURRENCY_PATTERN.matcher(currency).matches()) {
            throw new IllegalArgumentException(
                    "currency should match " + CURRENCY_PATTERN.pattern());
        }
    }
}
