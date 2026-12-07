package catalogue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Product;


public class InventoryManager {
    private final Map<String, Product> products = new HashMap<>();
    private final Map<String, List<Product>> byCategory = new HashMap<>();

    public boolean addProduct(Product product) {
        if (products.containsKey(product.getProductId())) {
            return false;
        }
        products.put(product.getProductId(), product);
        byCategory.computeIfAbsent(product.getCategory(), k -> new ArrayList<>()).add(product);
        return true;
    }

    public Product searchProduct(String productId) {
        return products.get(productId);
    }

    public boolean removeProduct(String productId) {
        Product removed = products.remove(productId);
        if (removed == null) {
            return false;
        }
        List<Product> sameCategory = byCategory.get(removed.getCategory());
        sameCategory.remove(removed);
        if (sameCategory.isEmpty()) {
            byCategory.remove(removed.getCategory());
        }
        return true;
    }


    public List<Product> findByCategory(String category) {
        return new ArrayList<>(byCategory.getOrDefault(category, new ArrayList<>()));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public int size() {
        return products.size();
    }
}