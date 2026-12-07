package catalogue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Product;

/** Product catalogue: O(1) average lookup by product code. */
public class InventoryManager {
    private final Map<String, Product> products = new HashMap<>();

    public boolean addProduct(Product product) {
        if (products.containsKey(product.getProductId())) {
            return false;                       // duplicate ID rejected
        }
        products.put(product.getProductId(), product);
        return true;
    }

    public Product searchProduct(String productId) {
        return products.get(productId);
    }

    public boolean removeProduct(String productId) {
        return products.remove(productId) != null;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }
}