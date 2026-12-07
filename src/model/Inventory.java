package model;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Stock held at ONE location (a store or a distribution centre). */
public class Inventory {
    private final Map<String, Integer> stock = new HashMap<>(); // productId -> quantity

    public boolean addStock(String productId, int qty) {
        if (qty <= 0) {
            return false;
        }
        int current = stock.getOrDefault(productId, 0);
        stock.put(productId, current + qty);
        return true;
    }

        public boolean removeStock(String productId, int qty) {
        if (qty <= 0) {
            return false;
        }
        int current = getQuantity(productId);
        if (current < qty) {
            return false;
        }
        if (current - qty == 0) {
            stock.remove(productId);
        } else {
            stock.put(productId, current - qty);
        }
        return true;
    }

    public int getQuantity(String productId) {
        return stock.getOrDefault(productId, 0);
    }

    public boolean hasProduct(String productId) {
        return getQuantity(productId) > 0;
    }

    public Set<String> getProductIds() {
        return stock.keySet();
    }
}
