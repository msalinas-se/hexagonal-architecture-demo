package com.example.hexagonal.application.port.input;

import com.example.hexagonal.domain.model.Order;

import java.util.List;

/**
 * Input port (driving port): defines the contract for creating an order.
 * The REST adapter depends on this interface, not on the service implementation.
 */
public interface CreateOrderUseCase {

    Order createOrder(CreateOrderCommand command);

    record CreateOrderCommand(
        String customerId,
        List<OrderItemCommand> items
    ) {}

    record OrderItemCommand(
        String productId,
        String productName,
        int quantity,
        double unitPrice,
        String currency
    ) {}
}
