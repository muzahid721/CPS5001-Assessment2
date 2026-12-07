package algorithms;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.ReplenishmentRequest;

/** Ranking queries built on the own sorting algorithms. */
public final class Ranking {

    private Ranking() {
        // utility class
    }

    // Products by units sold, highest first. Merge sort, O(n log n); stable, so ties keep their order. */
    public static List<Map.Entry<String, Integer>> productsByDemand(Map<String, Integer> unitsSold) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(unitsSold.entrySet());
        Sorting.mergeSort(list, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return list;
    }

    // Stores with the greatest total replenishment need. HashMap aggregation O(n) + quick sort O(s log s). */
    public static List<Map.Entry<String, Integer>> storesByRequirement(List<ReplenishmentRequest> requests) {
        Map<String, Integer> totalByStore = new HashMap<>();
        for (ReplenishmentRequest r : requests) {
            totalByStore.merge(r.getStoreId(), r.getQuantityRequired(), Integer::sum);
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(totalByStore.entrySet());
        Sorting.quickSort(list, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return list;
    }

    // First k items of an already-sorted list. */
    public static <T> List<T> topK(List<T> sorted, int k) {
        return new ArrayList<>(sorted.subList(0, Math.min(k, sorted.size())));
    }
}