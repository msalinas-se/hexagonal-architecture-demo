package com.example.hexagonal.infrastructure.adapter.output.notification;

import com.example.hexagonal.application.port.output.NotificationPort;
import com.example.hexagonal.domain.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Output adapter: implements NotificationPort using simple logging.
 * Could be swapped for an email/SMS adapter without touching any other layer.
 */
public class LogNotificationAdapter implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationAdapter.class);

    @Override
    public void notifyOrderCreated(Order order) {
        log.info("[NOTIFICATION] Order created - id={}, customer={}, total={}",
            order.getId(), order.getCustomerId(), order.total());
    }

    @Override
    public void notifyOrderStatusChanged(Order order) {
        log.info("[NOTIFICATION] Order status changed - id={}, newStatus={}",
            order.getId(), order.getStatus());
    }
}
