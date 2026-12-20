package ElectronicStore;

public class Product {
    private final int productId;
    private String productName;
    private String description;
    private double price;
    private int stockQuantity;

    public Product(int productId, String productName, String description, double price, int stockQuantity) {
        if (productId <= 0) throw new IllegalArgumentException("Product ID must be positive");
        validateName(productName);
        validatePrice(price);
        validateStock(stockQuantity);
        this.productId = productId;
        this.productName = productName;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }

    public void setProductName(String productName) {
        validateName(productName);
        this.productName = productName;
    }

    public void setDescription(String description) { this.description = description; }

    public void setPrice(double price) {
        validatePrice(price);
        this.price = price;
    }

    public void setStockQuantity(int stockQuantity) {
        validateStock(stockQuantity);
        this.stockQuantity = stockQuantity;
    }

    public void updateStock(int quantity) {
        long updatedStock = (long) stockQuantity + quantity;
        if (updatedStock < 0) {
            throw new IllegalArgumentException("Not enough stock for " + productName + " (available: " + stockQuantity + ")");
        }
        if (updatedStock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity is too large");
        }
        stockQuantity = (int) updatedStock;
    }

    public boolean isAvailable() { return stockQuantity > 0; }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name cannot be empty");
    }

    private static void validatePrice(double price) {
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Invalid product price");
    }

    private static void validateStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("Stock quantity cannot be negative");
    }

    @Override
    public String toString() {
        return String.format("Product\nid=%d\nname='%s'\ndescription=%s\nprice=%.2f\nstock=%d",
                productId, productName, description, price, stockQuantity);
    }
}
