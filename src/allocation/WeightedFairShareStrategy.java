package allocation;
import java.util.ArrayList;
import java.util.List;
import algorithms.Sorting;
import model.ReplenishmentRequest;


public class WeightedFairShareStrategy implements AllocationStrategy {
    private final double minFraction;

    public WeightedFairShareStrategy(double minFraction) {
        this.minFraction = minFraction;
    }

    @Override
    public String getName() {
        return String.format("Weighted fair share (min %.0f%%)", minFraction * 100);
    }

    @Override
    public List<Allocation> allocate(int available, List<ReplenishmentRequest> requests) {
        int n = requests.size();
        int[] give = new int[n];
        int[] need = new int[n];
        int total = 0;
        for (int i = 0; i < n; i++) {
            need[i] = requests.get(i).getQuantityRequired();
            total += need[i];
        }

        if (total <= available) {
            List<Allocation> all = new ArrayList<>();
            for (ReplenishmentRequest r : requests) {
                all.add(new Allocation(r, r.getQuantityRequired()));
            }
            return all;
        }

        int guaranteed = 0;
        for (int i = 0; i < n; i++) {
            give[i] = (int) (need[i] * minFraction);
            guaranteed += give[i];
        }
        if (guaranteed > available) {
            return new ProportionalStrategy().allocate(available, requests);
        }
        int remaining = available - guaranteed;
        for (int i = 0; i < n; i++) {
            need[i] -= give[i];
        }

        while (remaining > 0) {
            double totalWeight = 0;
            int active = 0;
            for (int i = 0; i < n; i++) {
                if (need[i] > 0) {
                    totalWeight += requests.get(i).getScore();
                    active++;
                }
            }
            if (active == 0) {
                break;
            }
            // Less than one unit per request left: shares would round to 0, so stop the rounds
            if (remaining < active) {
                giveCrumbsByUrgency(requests, give, need, remaining);
                break;
            }

            int givenThisRound = 0;
            for (int i = 0; i < n; i++) {
                if (need[i] > 0) {
                    int share = (int) (remaining * requests.get(i).getScore() / totalWeight);
                    share = Math.min(share, need[i]);
                    give[i] += share;
                    need[i] -= share;
                    givenThisRound += share;
                }
            }
            remaining -= givenThisRound;

            if (givenThisRound == 0) {
                giveCrumbsByUrgency(requests, give, need, remaining);
                break;
            }
        }

        List<Allocation> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            result.add(new Allocation(requests.get(i), give[i]));
        }
        return result;
    }

    /** Last units go to the most urgent requests: sort once O(n log n), not a full scan per unit. */
    private static void giveCrumbsByUrgency(List<ReplenishmentRequest> requests,
                                            int[] give, int[] need, int remaining) {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < need.length; i++) {
            if (need[i] > 0) {
                order.add(i);
            }
        }
        Sorting.mergeSort(order, (a, b) -> Double.compare(requests.get(b).getScore(), requests.get(a).getScore()));
        for (int i : order) {
            if (remaining == 0) {
                break;
            }
            int extra = Math.min(need[i], remaining);
            give[i] += extra;
            need[i] -= extra;
            remaining -= extra;
        }
    }
}