package com.nimbleways.springboilerplate.infrastructure.notification;

import com.nimbleways.springboilerplate.domain.port.out.NotificationPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

// WARN: Should not be changed during the exercise
@Service
public class NotificationServiceAdapter implements NotificationPort {

    @Override
    public void sendDelayNotification(int leadTime, String productName) {
    }

    @Override
    public void sendOutOfStockNotification(String productName) {
    }

    @Override
    public void sendExpirationNotification(String productName, LocalDate expiryDate) {
    }
}
