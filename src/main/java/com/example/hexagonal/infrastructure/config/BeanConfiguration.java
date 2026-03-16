package com.example.hexagonal.infrastructure.config;

import com.example.hexagonal.application.service.OrderService;
import com.example.hexagonal.infrastructure.adapter.output.notification.LogNotificationAdapter;
import com.example.hexagonal.infrastructure.adapter.output.persistence.OrderJpaRepository;
import com.example.hexagonal.infrastructure.adapter.output.persistence.OrderPersistenceAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring configuration: the only place that knows about all the adapters.
 * Keeps the application and domain layers free of Spring annotations.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public OrderPersistenceAdapter orderPersistenceAdapter(OrderJpaRepository jpaRepository) {
        return new OrderPersistenceAdapter(jpaRepository);
    }

    @Bean
    public LogNotificationAdapter logNotificationAdapter() {
        return new LogNotificationAdapter();
    }

    @Bean
    public OrderService orderService(
        OrderPersistenceAdapter persistenceAdapter,
        LogNotificationAdapter notificationAdapter
    ) {
        return new OrderService(persistenceAdapter, notificationAdapter);
    }
}
