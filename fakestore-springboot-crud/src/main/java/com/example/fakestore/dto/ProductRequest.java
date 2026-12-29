package com.example.fakestore.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 250, message = "Title cannot exceed 250 characters")
        String title,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal price,

        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotBlank(message = "Category is required")
        @Size(max = 120, message = "Category cannot exceed 120 characters")
        String category,

        @NotBlank(message = "Image URL is required")
        @Pattern(regexp = "^https?://.+", message = "Image must be a valid HTTP or HTTPS URL")
        @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
        String image,

        @Valid
        RatingRequest rating
) {}
