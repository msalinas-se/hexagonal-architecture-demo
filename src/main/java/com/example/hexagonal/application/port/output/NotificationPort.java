package com.example.hexagonal.application.port.output;

import com.example.hexagonal.domain.model.Order;

/**
 * Output port (driven port): defines what the application needs for notifications.
 * Could be implemented by email, SMS, push notifications, etc.
 */
public interface NotificationPort {
    void notifyOrderCreated(Order order);
    void notifyOrderStatusChanged(Order order);
}
