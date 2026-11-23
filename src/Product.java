public class Product {
    private String productId;
    private String productName;
    private String category;
    private int stock;

    public Product(String productId, String productName, String category, int stock) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.stock = stock;
    }
    public String getProductId() {
        return productId;
    }
    public String getProductName() {
        return productName;
    }
    public String getCategory() {
        return category;
    }
    public int getStock() {
        return stock;
    }
    public void setStock(int stock) {
        this.stock = stock;
    }
    @Override 
    public String toString() {
        return productId + " - " + productName + " (" + category + ")" + " stock: " + stock;
    }
}