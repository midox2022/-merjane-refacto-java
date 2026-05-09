package com.nimbleways.springboilerplate.services.processors;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.EnumMap;
import java.util.List;

import com.nimbleways.springboilerplate.entities.ProductType;

@Component
public class ProductProcessorFactory {
    private final EnumMap<ProductType, ProductProcessor> map = new EnumMap<>(ProductType.class);

    @Autowired
    public ProductProcessorFactory(List<ProductProcessor> processors) {
        processors.forEach(p -> map.put(p.getType(), p));
    }

    public ProductProcessor getProcessor(ProductType type) {
        return map.get(type);
    }
}
