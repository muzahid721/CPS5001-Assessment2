import java.util.ArrayList;
import java.util.List;


public class PriorityGreedyStrategy implements AllocationStrategy {

    @Override
    public String getName() {
        return "Priority greedy (heap)";
    }

    @Override
    public List<Allocation> allocate(int available, List<ReplenishmentRequest> requests) {
        RequestHeap heap = new RequestHeap();
        for (ReplenishmentRequest r : requests) {
            heap.insert(r);
        }

        List<Allocation> result = new ArrayList<>();
        int remaining = available;
        while (!heap.isEmpty()) {
            ReplenishmentRequest r = heap.poll();
            int give = Math.min(r.getQuantityRequired(), remaining);
            result.add(new Allocation(r, give));
            remaining -= give;
        }
        return result;
    }
}
