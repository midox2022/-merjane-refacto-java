package com.nimbleways.springboilerplate.infrastructure.persistence.repository;

import com.nimbleways.springboilerplate.infrastructure.persistence.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaOrderRepository extends JpaRepository<OrderJpaEntity, Long> {
}
