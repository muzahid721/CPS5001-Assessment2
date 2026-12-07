package allocation;
import java.util.ArrayList;
import java.util.List;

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
            for (int i = 0; i < n; i++) {
                if (need[i] > 0) {
                    totalWeight += requests.get(i).getScore();
                }
            }
            if (totalWeight == 0) {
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
                while (remaining > 0) {
                    int best = -1;
                    for (int i = 0; i < n; i++) {
                        if (need[i] > 0 && (best == -1
                                || requests.get(i).getScore() > requests.get(best).getScore())) {
                            best = i;
                        }
                    }
                    if (best == -1) {
                        break;
                    }
                    give[best]++;
                    need[best]--;
                    remaining--;
                }
            }
        }

        List<Allocation> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            result.add(new Allocation(requests.get(i), give[i]));
        }
        return result;
    }
}