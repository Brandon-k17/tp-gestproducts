package com.example.gestproducts.dto;

import java.math.BigDecimal;

public record ProductFilter(
        String name,
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {
}
