package model;
public class Product {
    private String productId;
    private String productName;
    private String category;
    private String supplierId;

    public Product(String productId, String productName, String category, String supplierId) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.supplierId = supplierId;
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

    public String getSupplierId() {
        return supplierId;
    }

    @Override
    public String toString() {
        return productId + " - " + productName + " (" + category + ") supplier: " + supplierId;
    }
}