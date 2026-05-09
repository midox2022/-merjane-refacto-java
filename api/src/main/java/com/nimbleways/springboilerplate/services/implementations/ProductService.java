package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.exception.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository pr;

    @Autowired
    private NotificationService ns;

    @Autowired
    private OrderRepository orderRepository;

    public void processOrder(Long orderId) {
        // Fetch order from repository - throws OrderNotFoundException if not found
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
        
        // Process each item in the order
        order.getItems().forEach(this::processOrderItem);
    }

    public void notifyDelay(int leadTime, Product p) {
        p.setLeadTime(leadTime);
        pr.save(p);
        ns.sendDelayNotification(leadTime, p.getName());
    }

    public void handleSeasonalProduct(Product p) {
        // Check if delivery date would exceed season end date
        if (LocalDate.now().plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            ns.sendOutOfStockNotification(p.getName());
            p.setAvailable(0);
            pr.save(p);
        }
        // Check if season hasn't started yet
        else if (p.getSeasonStartDate().isAfter(LocalDate.now())) {
            ns.sendOutOfStockNotification(p.getName());
            p.setAvailable(0);
            pr.save(p);
        }
        // Season is active, product is out of stock: announce delay for restocking
        else {
            notifyDelay(p.getLeadTime(), p);
        }
    }

    public void handleExpiredProduct(Product p) {
        // Product has expired: notify customer and mark as unavailable
        ns.sendExpirationNotification(p.getName(), p.getExpiryDate());
        p.setAvailable(0);
        pr.save(p);
    }

    public void processOrderItem(Product product) {
        switch (product.getType()) {
            case NORMAL:
                processNormalProduct(product);
                break;
            case SEASONAL:
                processSeasonalProduct(product);
                break;
            case EXPIRABLE:
                processExpirableProduct(product);
                break;
        }
    }

    private void processNormalProduct(Product product) {
        // NORMAL products: sell if in stock, otherwise announce delay for restocking
        if (product.getAvailable() > 0) {
            product.setAvailable(product.getAvailable() - 1);
            pr.save(product);
        } else {
            // Out of stock: notify customer of delay for restocking
            notifyDelay(product.getLeadTime(), product);
        }
    }

    private void processSeasonalProduct(Product product) {
        // SEASONAL products: only available during season (inclusive of start and end dates)
        boolean isInSeason = !LocalDate.now().isBefore(product.getSeasonStartDate()) &&
                            !LocalDate.now().isAfter(product.getSeasonEndDate());

        if (isInSeason && product.getAvailable() > 0) {
            // Season is active and product is in stock: sell it
            product.setAvailable(product.getAvailable() - 1);
            pr.save(product);
        } else {
            // Out of season or out of stock: handle according to specs
            handleSeasonalProduct(product);
        }
    }

    private void processExpirableProduct(Product product) {
        // EXPIRABLE products: can only be sold before expiry date
        boolean isNotExpired = product.getExpiryDate().isAfter(LocalDate.now());

        if (product.getAvailable() > 0 && isNotExpired) {
            // Product is in stock and not expired: sell it
            product.setAvailable(product.getAvailable() - 1);
            pr.save(product);
        } else {
            // Out of stock or expired: notify customer
            handleExpiredProduct(product);
        }
    }
}