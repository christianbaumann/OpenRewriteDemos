package dev.christianbaumann;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Order {

    private final String item;
    private final int quantity;
    private final LocalDate orderDate;

    public Order(String item, int quantity, String dateString) {
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("Item must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.item = item;
        this.quantity = quantity;
        this.orderDate = LocalDate.parse(dateString); // throws DateTimeParseException if invalid
    }

    public String getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double calculateTotal(double unitPrice) {
        return quantity * unitPrice;
    }
}
