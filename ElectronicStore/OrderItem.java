package ElectronicStore;

public class OrderItem {
    private final Product product;
    private int quantity;
    private final double unitPrice;

    public OrderItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Product cannot be null");
        validateQuantity(quantity, product);
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    public void setQuantity(int quantity) {
        validateQuantity(quantity, product);
        this.quantity = quantity;
    }

    public double calculateSubtotal() { return quantity * unitPrice; }

    private static void validateQuantity(int quantity, Product product) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (quantity > product.getStockQuantity() || !product.isAvailable()) throw new IllegalArgumentException("Not enough product stock");
    }

    @Override
    public String toString() {
        return String.format("OrderItem{product='%s', quantity=%d, unitPrice=%.2f, subtotal=%.2f}",
                product.getProductName(), quantity, unitPrice, calculateSubtotal());
    }
}
