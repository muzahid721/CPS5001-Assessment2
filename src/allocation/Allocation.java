package allocation;
import model.ReplenishmentRequest;

public class Allocation {
    private final ReplenishmentRequest request;
    private final int requested;
    private final int allocated;

    public Allocation(ReplenishmentRequest request, int allocated) {
        this.request = request;
        this.requested = request.getQuantityRequired();
        this.allocated = allocated;
    }

    public ReplenishmentRequest getRequest() { return request; }
    public int getRequested() { return requested; }
    public int getAllocated() { return allocated; }
    public int getShortfall() { return requested - allocated; }

    public double getFillRate() {
        return requested == 0 ? 1.0 : (double) allocated / requested;
    }

    @Override
    public String toString() {
        return String.format("%s %-5s %-8s got %3d / %3d (%3.0f%%)",
                request.getRequestId(), request.getStoreId(), request.getPriority(),
                allocated, requested, getFillRate() * 100);
    }
}