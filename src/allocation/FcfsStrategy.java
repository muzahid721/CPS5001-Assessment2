package allocation;
import java.util.ArrayList;
import java.util.List;

import model.ReplenishmentRequest;


public class FcfsStrategy implements AllocationStrategy {

    @Override
    public String getName() {
        return "First-come-first-served";
    }

    @Override
    public List<Allocation> allocate(int available, List<ReplenishmentRequest> requests) {
        List<Allocation> result = new ArrayList<>();
        int remaining = available;
        for (ReplenishmentRequest r : requests) {
            int give = Math.min(r.getQuantityRequired(), remaining);
            result.add(new Allocation(r, give));
            remaining -= give;
        }
        return result;
    }
}