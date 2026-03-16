package com.example.hexagonal.infrastructure.adapter.input.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
    @NotBlank String customerId,
    @NotEmpty @Valid List<OrderItemRequest> items
) {
    public record OrderItemRequest(
        @NotBlank String productId,
        @NotBlank String productName,
        int quantity,
        double unitPrice,
        @NotBlank String currency
    ) {}
}
