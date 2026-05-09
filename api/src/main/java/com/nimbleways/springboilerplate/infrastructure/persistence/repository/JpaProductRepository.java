package com.nimbleways.springboilerplate.infrastructure.persistence.repository;

import com.nimbleways.springboilerplate.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaProductRepository extends JpaRepository<ProductJpaEntity, Long> {
    Optional<ProductJpaEntity> findFirstByName(String name);
}
