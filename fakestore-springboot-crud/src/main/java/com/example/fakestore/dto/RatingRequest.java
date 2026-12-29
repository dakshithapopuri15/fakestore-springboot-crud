package com.example.fakestore.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record RatingRequest(
        @DecimalMin(value = "0.0", message = "Rating rate must be at least 0")
        @DecimalMax(value = "5.0", message = "Rating rate cannot exceed 5")
        BigDecimal rate,

        @Min(value = 0, message = "Rating count cannot be negative")
        Integer count
) {}
