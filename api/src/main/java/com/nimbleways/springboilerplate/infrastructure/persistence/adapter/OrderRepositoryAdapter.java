package com.nimbleways.springboilerplate.infrastructure.persistence.adapter;

import com.nimbleways.springboilerplate.domain.model.Order;
import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.port.out.OrderRepositoryPort;
import com.nimbleways.springboilerplate.infrastructure.persistence.entity.OrderJpaEntity;
import com.nimbleways.springboilerplate.infrastructure.persistence.repository.JpaOrderRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final JpaOrderRepository jpaOrderRepository;

    public OrderRepositoryAdapter(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jpaOrderRepository.findById(id).map(this::toDomain);
    }

    private Order toDomain(OrderJpaEntity entity) {
        Set<Product> products = entity.getItems().stream()
                .map(ProductRepositoryAdapter::toDomain)
                .collect(Collectors.toSet());
        return new Order(entity.getId(), products);
    }
}
