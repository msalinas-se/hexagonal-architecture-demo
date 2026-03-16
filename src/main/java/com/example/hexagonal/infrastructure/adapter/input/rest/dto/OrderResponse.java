package com.example.hexagonal.infrastructure.adapter.input.rest.dto;

import com.example.hexagonal.domain.model.Order;
import com.example.hexagonal.domain.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    String id,
    String customerId,
    String status,
    BigDecimal total,
    String currency,
    LocalDateTime createdAt,
    List<OrderItemResponse> items
) {
    public record OrderItemResponse(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        String currency,
        BigDecimal subtotal
    ) {}

    public static OrderResponse from(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
            .map(item -> new OrderItemResponse(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice().getAmount(),
                item.getUnitPrice().getCurrency(),
                item.subtotal().getAmount()
            ))
            .toList();

        return new OrderResponse(
            order.getId(),
            order.getCustomerId(),
            order.getStatus().name(),
            order.total().getAmount(),
            order.total().getCurrency(),
            order.getCreatedAt(),
            itemResponses
        );
    }
}
