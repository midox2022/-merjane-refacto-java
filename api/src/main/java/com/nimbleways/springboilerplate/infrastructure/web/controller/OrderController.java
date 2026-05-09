package com.nimbleways.springboilerplate.infrastructure.web.controller;

import com.nimbleways.springboilerplate.domain.port.in.ProcessOrderUseCase;
import com.nimbleways.springboilerplate.infrastructure.web.dto.ProcessOrderResponse;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final ProcessOrderUseCase processOrderUseCase;

    public OrderController(ProcessOrderUseCase processOrderUseCase) {
        this.processOrderUseCase = processOrderUseCase;
    }

    @PostMapping("{orderId}/processOrder")
    public ProcessOrderResponse processOrder(@PathVariable Long orderId) {
        return new ProcessOrderResponse(processOrderUseCase.processOrder(orderId));
    }
}
