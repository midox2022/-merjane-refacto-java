package com.nimbleways.springboilerplate.domain.port.in;

import com.nimbleways.springboilerplate.domain.model.Product;

public interface NotifyProductDelayUseCase {
    void notifyDelay(int leadTime, Product product);
}
