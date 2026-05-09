package com.nimbleways.springboilerplate.application.handler;

import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.domain.port.in.NotifyProductDelayUseCase;
import com.nimbleways.springboilerplate.domain.port.in.ProductHandler;
import com.nimbleways.springboilerplate.domain.port.out.NotificationPort;
import com.nimbleways.springboilerplate.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class ExpirableProductHandler implements ProductHandler {

    private final ProductRepositoryPort productRepositoryPort;
    private final NotificationPort notificationPort;
    private final NotifyProductDelayUseCase notifyProductDelayUseCase;

    public ExpirableProductHandler(ProductRepositoryPort productRepositoryPort,
                                   NotificationPort notificationPort,
                                   NotifyProductDelayUseCase notifyProductDelayUseCase) {
        this.productRepositoryPort = productRepositoryPort;
        this.notificationPort = notificationPort;
        this.notifyProductDelayUseCase = notifyProductDelayUseCase;
    }

    @Override
    public ProductType getProductType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void handle(Product product) {
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        if (product.getAvailable() > 0 && product.getExpiryDate().isAfter(now)) {
            // In stock and not expired: sell normally
            product.setAvailable(product.getAvailable() - 1);
            productRepositoryPort.save(product);
        } else if (!product.getExpiryDate().isAfter(now)) {
            // Expired: mark unavailable and notify
            notificationPort.sendExpirationNotification(product.getName(), product.getExpiryDate());
            product.setAvailable(0);
            productRepositoryPort.save(product);
        } else {
            // Out of stock but not expired: notify delay like a normal product
            notifyProductDelayUseCase.notifyDelay(product.getLeadTime(), product);
        }
    }
}
