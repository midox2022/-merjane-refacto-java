package com.nimbleways.springboilerplate.services.processors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

@Component
public class ExpirableProductProcessor implements ProductProcessor {
    private final ProductRepository pr;
    private final NotificationService ns;

    @Autowired
    public ExpirableProductProcessor(ProductRepository pr, NotificationService ns) {
        this.pr = pr;
        this.ns = ns;
    }

    @Override
    public ProductType getType() { return ProductType.EXPIRABLE; }

    private LocalDate toLocalDate(Instant i) {
        return i == null ? null : i.atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    public void process(Product product) {
        LocalDate now = LocalDate.now();
        LocalDate expiry = toLocalDate(product.getExpiryDate());

        boolean isNotExpired = expiry != null ? expiry.isAfter(now) : true;

        if (product.getAvailable() != null && product.getAvailable() > 0 && isNotExpired) {
            product.setAvailable(product.getAvailable() - 1);
            pr.save(product);
        } else {
            ns.sendExpirationNotification(product.getName(), product.getExpiryDate() == null ? null : toLocalDate(product.getExpiryDate()));
            product.setAvailable(0);
            pr.save(product);
        }
    }
}
