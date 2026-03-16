package com.example.hexagonal.application.service;

import com.example.hexagonal.application.port.input.CreateOrderUseCase;
import com.example.hexagonal.application.port.input.GetOrderUseCase;
import com.example.hexagonal.application.port.input.ListOrdersUseCase;
import com.example.hexagonal.application.port.input.UpdateOrderStatusUseCase;
import com.example.hexagonal.application.port.output.NotificationPort;
import com.example.hexagonal.application.port.output.OrderRepositoryPort;
import com.example.hexagonal.domain.exception.OrderNotFoundException;
import com.example.hexagonal.domain.model.Money;
import com.example.hexagonal.domain.model.Order;
import com.example.hexagonal.domain.model.OrderItem;
import com.example.hexagonal.domain.model.OrderStatus;

import java.util.List;

/**
 * Application service: orchestrates domain logic and coordinates ports.
 * Implements all input ports and depends on output ports (injected via constructor).
 * No framework annotations here — wiring is done in BeanConfiguration.
 */
public class OrderService implements CreateOrderUseCase, GetOrderUseCase,
        ListOrdersUseCase, UpdateOrderStatusUseCase {

    private final OrderRepositoryPort orderRepository;
    private final NotificationPort notificationPort;

    public OrderService(OrderRepositoryPort orderRepository, NotificationPort notificationPort) {
        this.orderRepository = orderRepository;
        this.notificationPort = notificationPort;
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        List<OrderItem> items = command.items().stream()
            .map(i -> new OrderItem(
                i.productId(),
                i.productName(),
                i.quantity(),
                Money.of(i.unitPrice(), i.currency())
            ))
            .toList();

        Order order = Order.create(command.customerId(), items);
        Order saved = orderRepository.save(order);
        notificationPort.notifyOrderCreated(saved);
        return saved;
    }

    @Override
    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    public List<Order> listOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Override
    public Order updateStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));

        switch (newStatus) {
            case CONFIRMED -> order.confirm();
            case SHIPPED   -> order.ship();
            case DELIVERED -> order.deliver();
            case CANCELLED -> order.cancel();
            default -> throw new IllegalArgumentException("Cannot transition to status: " + newStatus);
        }

        Order saved = orderRepository.save(order);
        notificationPort.notifyOrderStatusChanged(saved);
        return saved;
    }
}
