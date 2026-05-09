package com.nimbleways.springboilerplate.infrastructure.persistence.adapter;

import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.port.out.ProductRepositoryPort;
import com.nimbleways.springboilerplate.infrastructure.persistence.entity.ProductJpaEntity;
import com.nimbleways.springboilerplate.infrastructure.persistence.repository.JpaProductRepository;
import org.springframework.stereotype.Component;

@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final JpaProductRepository jpaProductRepository;

    public ProductRepositoryAdapter(JpaProductRepository jpaProductRepository) {
        this.jpaProductRepository = jpaProductRepository;
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = toEntity(product);
        ProductJpaEntity saved = jpaProductRepository.save(entity);
        return toDomain(saved);
    }

    public static Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getLeadTime(),
                entity.getAvailable(),
                entity.getType(),
                entity.getName(),
                entity.getExpiryDate(),
                entity.getSeasonStartDate(),
                entity.getSeasonEndDate()
        );
    }

    private static ProductJpaEntity toEntity(Product product) {
        return new ProductJpaEntity(
                product.getId(),
                product.getLeadTime(),
                product.getAvailable(),
                product.getType(),
                product.getName(),
                product.getExpiryDate(),
                product.getSeasonStartDate(),
                product.getSeasonEndDate()
        );
    }
}
