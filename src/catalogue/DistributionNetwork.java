package catalogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import algorithms.Sorting;
import model.DistributionCenter;
import model.Store;

/** The whole network of stores and distribution centres. */
public class DistributionNetwork {
    private final Map<String, Store> stores = new HashMap<>();
    private final Map<String, DistributionCenter> centres = new HashMap<>();

    public boolean addStore(Store store) {
        if (stores.containsKey(store.getStoreId())) {
            return false;
        }
        stores.put(store.getStoreId(), store);
        return true;
    }

    public boolean removeStore(String storeId) {
        return stores.remove(storeId) != null;
    }

    public Store getStore(String storeId) {
        return stores.get(storeId);
    }

    public Map<String, Store> getStores() {
        return Collections.unmodifiableMap(stores);       // read-only view for other classes
    }

    public boolean addCentre(DistributionCenter dc) {
        if (centres.containsKey(dc.getCenterId())) {
            return false;
        }
        centres.put(dc.getCenterId(), dc);
        return true;
    }

    public boolean removeCentre(String centerId) {
        return centres.remove(centerId) != null;
    }

    public DistributionCenter getCentre(String centerId) {
        return centres.get(centerId);
    }

    /**
     * Distribution centres holding a product, best-stocked first.
     * O(D) scan + O(D log D) merge sort. D (number of DCs) is small (tens),
     * so this is cheaper to maintain than a separate product -> DC index.
     */
    public List<DistributionCenter> findCentresHolding(String productId) {
        List<DistributionCenter> result = new ArrayList<>();
        for (DistributionCenter dc : centres.values()) {
            if (dc.getInventory().hasProduct(productId)) {
                result.add(dc);
            }
        }
        Sorting.mergeSort(result, Comparator.comparingInt(
                (DistributionCenter dc) -> dc.getInventory().getQuantity(productId)).reversed());
        return result;
    }
}