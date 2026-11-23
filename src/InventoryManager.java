import java.util.HashMap;

public class InventoryManager {
    private HashMap<String, Product> products;

    public InventoryManager() {
        products = new HashMap<>();
    }

    //add product
    public void addProduct(Product product) {
        products.put(product.getProductId(), product);
        System.out.println("Product Added Successfully.");
    }

    // searching
    public Product searchProduct(String productId) {
        return products.get(productId);
    }

    // Remove
    public void removeProduct(String productId) {

        if (products.containsKey(productId)) {
            products.remove(productId);
            System.out.println("Product removed successfully.");
        } else {
            System.out.println("Product not found.");
        }
    }

    // stock update
    public void updateStock(String productId, int newStock) {

        Product product = products.get(productId);

        if (product != null) {
            product.setStock(newStock);
            System.out.println("Stock Updated Successfully.");
        } else {
            System.out.println("Product Not Found.");
        }

    }

    // product display
    public void displayProducts() {

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        for (Product product : products.values()) {
            System.out.println(product);
        }
    }
}