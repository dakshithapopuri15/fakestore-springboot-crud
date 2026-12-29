package com.example.fakestore.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String title,
        BigDecimal price,
        String description,
        String category,
        String image,
        RatingResponse rating
) {
    public record RatingResponse(BigDecimal rate, Integer count) {}
}
