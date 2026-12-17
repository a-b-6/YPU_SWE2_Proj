package com.example.order;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * Business rules:
 *  - quantity must be greater than zero
 *  - unit price must be greater than zero
 *  - a 10% discount applies when the subtotal is greater than 100
 */
@Service
public class OrderService {

    private final PaymentGateway gateway;
    private final Map<String, Order> store = new ConcurrentHashMap<>();

    public OrderService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public Order checkout(String customerId, int quantity, double unitPrice) {

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer id is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive");
        }

        double subtotal = quantity * unitPrice;
        double total = applyDiscount(subtotal);

        boolean paid = gateway.charge(customerId, total);
        String status = paid ? "PAID" : "FAILED";

        Order order = new Order(UUID.randomUUID().toString(), customerId, quantity, unitPrice, total, status);
        store.put(order.getId(), order);
        return order;
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    private double applyDiscount(double subtotal) {
        if (subtotal > 100) {
            return subtotal * 0.90;
        }
        return subtotal;
    }
}
