package com.example.hexagonal.application.port.input;

import com.example.hexagonal.domain.model.Order;
import com.example.hexagonal.domain.model.OrderStatus;

/**
 * Input port (driving port): defines the contract for advancing the order status.
 */
public interface UpdateOrderStatusUseCase {
    Order updateStatus(String orderId, OrderStatus newStatus);
}
