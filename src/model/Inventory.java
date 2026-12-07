package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;


public class Inventory {
    private final Map<String, Integer> stock = new HashMap<>();
    private final TreeMap<Integer, Set<String>> byQuantity = new TreeMap<>();

    public boolean addStock(String productId, int qty) {
        if (qty <= 0) {
            return false;
        }
        int current = stock.getOrDefault(productId, 0);
        stock.put(productId, current + qty);
        reindex(productId, current, current + qty);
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
        reindex(productId, current, current - qty);
        return true;
    }


    private void reindex(String productId, int oldQty, int newQty) {
        if (oldQty > 0) {
            Set<String> ids = byQuantity.get(oldQty);
            ids.remove(productId);
            if (ids.isEmpty()) {
                byQuantity.remove(oldQty);
            }
        }
        if (newQty > 0) {
            byQuantity.computeIfAbsent(newQty, k -> new HashSet<>()).add(productId);
        }
    }

    public List<String> getProductsBelow(int threshold) {
        List<String> result = new ArrayList<>();
        for (Set<String> ids : byQuantity.headMap(threshold).values()) {
            result.addAll(ids);
        }
        return result;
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