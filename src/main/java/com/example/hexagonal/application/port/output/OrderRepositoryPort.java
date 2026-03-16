package com.example.hexagonal.application.port.output;

import com.example.hexagonal.domain.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Output port (driven port): defines what the application needs from persistence.
 * The application layer depends on this interface; the JPA adapter implements it.
 */
public interface OrderRepositoryPort {
    Order save(Order order);
    Optional<Order> findById(String id);
    List<Order> findByCustomerId(String customerId);
}
