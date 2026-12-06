import java.util.List;


public interface AllocationStrategy {
    String getName();


    List<Allocation> allocate(int available, List<ReplenishmentRequest> requests);
}