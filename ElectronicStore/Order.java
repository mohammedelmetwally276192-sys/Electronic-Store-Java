package ElectronicStore;

import java.time.LocalDate;
import java.util.ArrayList;

public class Order {
    private final int orderId;
    private final String customerName;
    private final LocalDate orderDate;
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private boolean completed;

    public Order(int orderId, String customerName) {
        if (orderId <= 0) throw new IllegalArgumentException("Order ID must be positive");
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        this.orderId = orderId;
        this.customerName = customerName;
        this.orderDate = LocalDate.now();
    }

    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public LocalDate getOrderDate() { return orderDate; }
    public boolean isCompleted() { return completed; }
    public ArrayList<OrderItem> getItems() { return new ArrayList<>(items); }

    public void addItem(Product product, int quantity) {
        ensureOpen();
        if (product == null) throw new IllegalArgumentException("Product cannot be null");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        for (OrderItem item : items) {
            if (item.getProduct().getProductId() == product.getProductId()) {
                long combinedQuantity = (long) item.getQuantity() + quantity;
                if (combinedQuantity > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("Quantity is too large");
                }
                item.setQuantity((int) combinedQuantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    public boolean removeItem(int productId) {
        ensureOpen();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getProductId() == productId) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) total += item.calculateSubtotal();
        return total;
    }

    public void checkout() {
        ensureOpen();
        if (items.isEmpty()) throw new IllegalStateException("Cannot checkout an empty order");

        for (OrderItem item : items) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                throw new IllegalArgumentException("Not enough stock for " + item.getProduct().getProductName());
            }
        }
        for (OrderItem item : items) item.getProduct().updateStock(-item.getQuantity());
        completed = true;
    }

    private void ensureOpen() {
        if (completed) throw new IllegalStateException("Order is already completed");
    }

    @Override
    public String toString() {
        return String.format("Order{id=%d, customer='%s', date=%s, items=%d, total=%.2f, completed=%b}",
                orderId, customerName, orderDate, items.size(), calculateTotal(), completed);
    }
}
