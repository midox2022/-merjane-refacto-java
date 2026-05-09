package com.nimbleways.springboilerplate.application.handler;

import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.domain.port.in.NotifyProductDelayUseCase;
import com.nimbleways.springboilerplate.domain.port.in.ProductHandler;
import com.nimbleways.springboilerplate.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;

@Service
public class NormalProductHandler implements ProductHandler {

    private final ProductRepositoryPort productRepositoryPort;
    private final NotifyProductDelayUseCase notifyProductDelayUseCase;

    public NormalProductHandler(ProductRepositoryPort productRepositoryPort,
                                NotifyProductDelayUseCase notifyProductDelayUseCase) {
        this.productRepositoryPort = productRepositoryPort;
        this.notifyProductDelayUseCase = notifyProductDelayUseCase;
    }

    @Override
    public ProductType getProductType() {
        return ProductType.NORMAL;
    }

    @Override
    public void handle(Product product) {
        if (product.getAvailable() > 0) {
            product.setAvailable(product.getAvailable() - 1);
            productRepositoryPort.save(product);
        } else if (product.getLeadTime() > 0) {
            notifyProductDelayUseCase.notifyDelay(product.getLeadTime(), product);
        }
    }
}
