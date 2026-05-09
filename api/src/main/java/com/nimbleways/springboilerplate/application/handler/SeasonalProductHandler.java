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
public class SeasonalProductHandler implements ProductHandler {

    private final ProductRepositoryPort productRepositoryPort;
    private final NotificationPort notificationPort;
    private final NotifyProductDelayUseCase notifyProductDelayUseCase;

    public SeasonalProductHandler(ProductRepositoryPort productRepositoryPort,
                                  NotificationPort notificationPort,
                                  NotifyProductDelayUseCase notifyProductDelayUseCase) {
        this.productRepositoryPort = productRepositoryPort;
        this.notificationPort = notificationPort;
        this.notifyProductDelayUseCase = notifyProductDelayUseCase;
    }

    @Override
    public ProductType getProductType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void handle(Product product) {
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        if (now.isAfter(product.getSeasonStartDate())
                && now.isBefore(product.getSeasonEndDate())
                && product.getAvailable() > 0) {
            product.setAvailable(product.getAvailable() - 1);
            productRepositoryPort.save(product);
        } else if (now.plusDays(product.getLeadTime()).isAfter(product.getSeasonEndDate())) {
            notificationPort.sendOutOfStockNotification(product.getName());
            product.setAvailable(0);
            productRepositoryPort.save(product);
        } else if (product.getSeasonStartDate().isAfter(now)) {
            notificationPort.sendOutOfStockNotification(product.getName());
            productRepositoryPort.save(product);
        } else {
            notifyProductDelayUseCase.notifyDelay(product.getLeadTime(), product);
        }
    }
}
