package com.example.hexagonal.application.port.input;

import com.example.hexagonal.domain.model.Order;

import java.util.List;

/**
 * Input port (driving port): defines the contract for listing orders by customer.
 */
public interface ListOrdersUseCase {
    List<Order> listOrdersByCustomer(String customerId);
}
