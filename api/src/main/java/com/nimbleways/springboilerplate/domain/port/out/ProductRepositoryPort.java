package com.nimbleways.springboilerplate.domain.port.out;

import com.nimbleways.springboilerplate.domain.model.Product;

public interface ProductRepositoryPort {
    Product save(Product product);
}
