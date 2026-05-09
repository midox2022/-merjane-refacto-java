package com.nimbleways.springboilerplate.controllers;

import com.nimbleways.springboilerplate.domain.model.ProductType;
import com.nimbleways.springboilerplate.domain.port.out.NotificationPort;
import com.nimbleways.springboilerplate.infrastructure.persistence.entity.OrderJpaEntity;
import com.nimbleways.springboilerplate.infrastructure.persistence.entity.ProductJpaEntity;
import com.nimbleways.springboilerplate.infrastructure.persistence.repository.JpaOrderRepository;
import com.nimbleways.springboilerplate.infrastructure.persistence.repository.JpaProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
public class MyControllerIntegrationTests {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private NotificationPort notificationPort;

        @Autowired
        private JpaOrderRepository jpaOrderRepository;

        @Autowired
        private JpaProductRepository jpaProductRepository;

        @Test
        public void processOrderShouldReturn() throws Exception {
                List<ProductJpaEntity> allProducts = createProducts();
                Set<ProductJpaEntity> orderItems = new HashSet<>(allProducts);
                OrderJpaEntity order = createOrder(orderItems);
                jpaProductRepository.saveAll(allProducts);
                order = jpaOrderRepository.save(order);
                mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId())
                                .contentType("application/json"))
                                .andExpect(status().isOk());
                OrderJpaEntity resultOrder = jpaOrderRepository.findById(order.getId()).get();
                assertEquals(resultOrder.getId(), order.getId());
        }

        private static OrderJpaEntity createOrder(Set<ProductJpaEntity> products) {
                OrderJpaEntity order = new OrderJpaEntity();
                order.setItems(products);
                return order;
        }

        private static List<ProductJpaEntity> createProducts() {
                List<ProductJpaEntity> products = new ArrayList<>();
                products.add(new ProductJpaEntity(null, 15, 30, ProductType.NORMAL, "USB Cable", null, null, null));
                products.add(new ProductJpaEntity(null, 10, 0, ProductType.NORMAL, "USB Dongle", null, null, null));
                products.add(new ProductJpaEntity(null, 15, 30, ProductType.EXPIRABLE, "Butter", LocalDate.now(ZoneOffset.UTC).plusDays(26), null, null));
                products.add(new ProductJpaEntity(null, 90, 6, ProductType.EXPIRABLE, "Milk", LocalDate.now(ZoneOffset.UTC).minusDays(2), null, null));
                products.add(new ProductJpaEntity(null, 15, 30, ProductType.SEASONAL, "Watermelon", null, LocalDate.now(ZoneOffset.UTC).minusDays(2), LocalDate.now(ZoneOffset.UTC).plusDays(58)));
                products.add(new ProductJpaEntity(null, 15, 30, ProductType.SEASONAL, "Grapes", null, LocalDate.now(ZoneOffset.UTC).plusDays(180), LocalDate.now(ZoneOffset.UTC).plusDays(240)));
                return products;
        }
}
