package com.example.order;

public class Order {

    private final String id;
    private final String customerId;
    private final int quantity;
    private final double unitPrice;
    private final double total;
    private final String status;

    public Order(String id, String customerId, int quantity, double unitPrice, double total, String status) {
        this.id = id;
        this.customerId = customerId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.total = total;
        this.status = status;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
}
