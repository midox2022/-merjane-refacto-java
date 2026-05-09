package com.nimbleways.springboilerplate.services.processors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

@Component
public class NormalProductProcessor implements ProductProcessor {
    private final ProductRepository pr;
    private final NotificationService ns;

    @Autowired
    public NormalProductProcessor(ProductRepository pr, NotificationService ns) {
        this.pr = pr;
        this.ns = ns;
    }

    @Override
    public ProductType getType() { return ProductType.NORMAL; }

    @Override
    public void process(Product product) {
        if (product.getAvailable() != null && product.getAvailable() > 0) {
            product.setAvailable(product.getAvailable() - 1);
            pr.save(product);
        } else {
            ns.sendDelayNotification(product.getLeadTime(), product.getName());
        }
    }
}
