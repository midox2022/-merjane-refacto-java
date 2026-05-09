package com.nimbleways.springboilerplate.application.service;

import com.nimbleways.springboilerplate.domain.exception.OrderNotFoundException;
import com.nimbleways.springboilerplate.domain.model.Order;
import com.nimbleways.springboilerplate.domain.model.Product;
import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.domain.port.in.ProcessOrderUseCase;
import com.nimbleways.springboilerplate.domain.port.in.ProductHandler;
import com.nimbleways.springboilerplate.domain.port.out.OrderRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService implements ProcessOrderUseCase {

    private final OrderRepositoryPort orderRepositoryPort;
    private final Map<ProductType, ProductHandler> handlers;

    public OrderService(OrderRepositoryPort orderRepositoryPort, List<ProductHandler> handlerList) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(ProductHandler::getProductType, h -> h));
    }

    @Override
    @Transactional
    public Long processOrder(Long orderId) {
        Order order = orderRepositoryPort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        for (Product product : order.getItems()) {
            ProductHandler handler = handlers.get(product.getType());
            if (handler != null) {
                handler.handle(product);
            }
        }

        return order.getId();
    }
}
