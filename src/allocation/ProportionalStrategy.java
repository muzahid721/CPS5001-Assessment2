package allocation;
import java.util.ArrayList;
import java.util.List;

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

        int leftover = available - used;
        while (leftover > 0) {
            int best = 0;
            for (int j = 1; j < n; j++) {
                if (fraction[j] > fraction[best]) {
                    best = j;
                }
            }
            give[best]++;
            fraction[best] = -1;
            leftover--;
        }

        for (int i = 0; i < n; i++) {
            result.add(new Allocation(requests.get(i), give[i]));
        }
        return result;
    }
}