package com.nimbleways.springboilerplate.application.service;

import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.port.in.NotifyProductDelayUseCase;
import com.nimbleways.springboilerplate.domain.port.out.NotificationPort;
import com.nimbleways.springboilerplate.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;

@Service
public class ProductService implements NotifyProductDelayUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final NotificationPort notificationPort;

    public ProductService(ProductRepositoryPort productRepositoryPort, NotificationPort notificationPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public void notifyDelay(int leadTime, Product product) {
        product.setLeadTime(leadTime);
        productRepositoryPort.save(product);
        notificationPort.sendDelayNotification(leadTime, product.getName());
    }
}
