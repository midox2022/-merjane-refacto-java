package com.nimbleways.springboilerplate.domain.port.out;

import com.nimbleways.springboilerplate.domain.model.Order;

import java.util.Optional;

public interface OrderRepositoryPort {
    Optional<Order> findById(Long id);
}
