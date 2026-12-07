package allocation;
import java.util.List;

import model.ReplenishmentRequest;


public interface AllocationStrategy {
    String getName();


    List<Allocation> allocate(int available, List<ReplenishmentRequest> requests);
}