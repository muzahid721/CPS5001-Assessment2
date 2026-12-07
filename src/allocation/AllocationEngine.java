package allocation;
import java.util.List;
import java.util.Map;

import model.DistributionCenter;
import model.ReplenishmentRequest;
import model.Store;
import queue.RequestHeap;


public class AllocationEngine {
    private final RequestHeap backlog = new RequestHeap();

    public List<Allocation> run(AllocationStrategy strategy, DistributionCenter dc, String productId,
                                List<ReplenishmentRequest> requests, Map<String, Store> stores) {
        int available = dc.getInventory().getQuantity(productId);
        List<Allocation> plan = strategy.allocate(available, requests);

        for (Allocation a : plan) {
            ReplenishmentRequest r = a.getRequest();

            if (a.getAllocated() > 0) {
                dc.getInventory().removeStock(productId, a.getAllocated());
                stores.get(r.getStoreId()).getInventory().addStock(productId, a.getAllocated());
            }

            if (backlog.contains(r.getRequestId())) {
                backlog.remove(r.getRequestId());
            }
            if (a.getShortfall() > 0) {
                r.setQuantityRequired(a.getShortfall());
                backlog.insert(r);
            }
        }
        return plan;
    }

    public RequestHeap getBacklog() {
        return backlog;
    }
}
