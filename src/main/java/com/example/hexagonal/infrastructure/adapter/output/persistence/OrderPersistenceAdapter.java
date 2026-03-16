package com.example.hexagonal.infrastructure.adapter.output.persistence;

import com.example.hexagonal.application.port.output.OrderRepositoryPort;
import com.example.hexagonal.domain.model.Money;
import com.example.hexagonal.domain.model.Order;
import com.example.hexagonal.domain.model.OrderItem;
import com.example.hexagonal.infrastructure.adapter.output.persistence.entity.OrderEntity;
import com.example.hexagonal.infrastructure.adapter.output.persistence.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

/**
 * Output adapter: implements the OrderRepositoryPort using Spring Data JPA.
 * Maps between domain objects and JPA entities — the domain stays clean.
 */
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository jpaRepository;

    public OrderPersistenceAdapter(OrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = toEntity(order);
        entity.getItems().forEach(item -> item.setOrder(entity));
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Order> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Order> findByCustomerId(String customerId) {
        return jpaRepository.findByCustomerId(customerId).stream()
            .map(this::toDomain)
            .toList();
    }

    private OrderEntity toEntity(Order order) {
        OrderEntity entity = OrderEntity.builder()
            .id(order.getId())
            .customerId(order.getCustomerId())
            .status(order.getStatus())
            .createdAt(order.getCreatedAt())
            .build();

        List<OrderItemEntity> itemEntities = order.getItems().stream()
            .map(item -> OrderItemEntity.builder()
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice().getAmount())
                .currency(item.getUnitPrice().getCurrency())
                .order(entity)
                .build())
            .toList();

        entity.setItems(new java.util.ArrayList<>(itemEntities));
        return entity;
    }

    private Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
            .map(item -> new OrderItem(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                new Money(item.getUnitPrice(), item.getCurrency())
            ))
            .toList();

        return Order.reconstitute(
            entity.getId(),
            entity.getCustomerId(),
            items,
            entity.getStatus(),
            entity.getCreatedAt()
        );
    }
}
