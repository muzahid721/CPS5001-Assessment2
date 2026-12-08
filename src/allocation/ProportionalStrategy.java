package allocation;
import java.util.ArrayList;
import java.util.List;
import algorithms.Sorting;
import model.ReplenishmentRequest;


public class ProportionalStrategy implements AllocationStrategy {

    @Override
    public String getName() {
        return "Proportional share";
    }

    @Override
    public List<Allocation> allocate(int available, List<ReplenishmentRequest> requests) {
        int n = requests.size();
        int total = 0;
        for (ReplenishmentRequest r : requests) {
            total += r.getQuantityRequired();
        }

        List<Allocation> result = new ArrayList<>();
        if (total <= available) {
            for (ReplenishmentRequest r : requests) {
                result.add(new Allocation(r, r.getQuantityRequired()));
            }
            return result;
        }

        int[] give = new int[n];
        double[] fraction = new double[n];
        int used = 0;
        for (int i = 0; i < n; i++) {
            double exact = (double) available * requests.get(i).getQuantityRequired() / total;
            give[i] = (int) exact;
            fraction[i] = exact - give[i];
            used += give[i];
        }

        int leftover = available - used;                        // always fewer than n units
        // Largest remainder: sort the indices once by fractional part (own merge sort, O(n log n))
        // instead of scanning all n requests for every leftover unit (O(n * leftover) = O(n^2)).
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            order.add(i);
        }
        Sorting.mergeSort(order, (a, b) -> Double.compare(fraction[b], fraction[a]));
        for (int k = 0; k < leftover; k++) {
            give[order.get(k)]++;                               // each request gets at most one extra
        }

        for (int i = 0; i < n; i++) {
            result.add(new Allocation(requests.get(i), give[i]));
        }
        return result;
    }
}