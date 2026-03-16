package com.example.hexagonal.application.port.input;

import com.example.hexagonal.domain.model.Order;

/**
 * Input port (driving port): defines the contract for retrieving an order.
 */
public interface GetOrderUseCase {
    Order getOrder(String orderId);
}
