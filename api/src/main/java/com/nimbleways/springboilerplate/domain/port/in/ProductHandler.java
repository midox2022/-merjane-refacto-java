package com.nimbleways.springboilerplate.domain.port.in;

import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.model.ProductType;

public interface ProductHandler {
    ProductType getProductType();
    void handle(Product product);
}
