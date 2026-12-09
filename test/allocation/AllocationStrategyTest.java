package allocation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import model.DistributionCenter;
import model.Priority;
import model.ReplenishmentRequest;
import model.Store;

class AllocationStrategyTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);


    private static List<ReplenishmentRequest> briefScenario() {
        List<ReplenishmentRequest> list = new ArrayList<>();
        list.add(new ReplenishmentRequest("S001", "P001", 200, 80, 20.0, Priority.NORMAL, NOW, NOW.plusHours(72)));
        list.add(new ReplenishmentRequest("S002", "P001", 150, 5, 25.0, Priority.HIGH, NOW, NOW.plusHours(12)));
        list.add(new ReplenishmentRequest("S003", "P001", 100, 40, 10.0, Priority.LOW, NOW, NOW.plusHours(96)));
        list.add(new ReplenishmentRequest("S004", "P001", 200, 0, 30.0, Priority.CRITICAL, NOW, NOW.plusHours(6)));
        list.add(new ReplenishmentRequest("S005", "P001", 100, 20, 15.0, Priority.NORMAL, NOW, NOW.plusHours(48)));
        for (ReplenishmentRequest r : list) {
            r.updateScore(NOW);
        }
        return list;
    }

    private static List<AllocationStrategy> strategies() {
        return List.of(new FcfsStrategy(), new ProportionalStrategy(),
                new PriorityGreedyStrategy(), new WeightedFairShareStrategy(0.2));
    }

    @Test
    void neverGivesMoreThanRequestedOrAvailable() {
        for (AllocationStrategy s : strategies()) {
            List<Allocation> plan = s.allocate(500, briefScenario());
            int total = 0;
            for (Allocation a : plan) {
                assertTrue(a.getAllocated() >= 0, s.getName());
                assertTrue(a.getAllocated() <= a.getRequested(), s.getName());
                total += a.getAllocated();
            }
            assertEquals(500, total, s.getName() + " should use all stock when demand exceeds supply");
        }
    }

    @Test
    void everyoneIsFullyServedWhenStockIsEnough() {
        for (AllocationStrategy s : strategies()) {
            for (Allocation a : s.allocate(1000, briefScenario())) {
                assertEquals(a.getRequested(), a.getAllocated(), s.getName());
            }
        }
    }

    @Test
    void weightedFairShareGivesExpectedSplitWithNoStarvation() {
        List<Allocation> plan = new WeightedFairShareStrategy(0.2).allocate(500, briefScenario());
        int[] expected = {80, 129, 47, 168, 76};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], plan.get(i).getAllocated());
        }
        assertEquals(0, AllocationMetrics.starved(plan));
    }

    @Test
    void engineMovesStockAndBacklogsShortfalls() {
        DistributionCenter dc = new DistributionCenter("DC001", "Central", "London");
        dc.getInventory().addStock("P001", 500);
        Map<String, Store> stores = new HashMap<>();
        for (String id : new String[]{"S001", "S002", "S003", "S004", "S005"}) {
            stores.put(id, new Store(id, "Store " + id, "London"));
        }

        AllocationEngine engine = new AllocationEngine();
        engine.run(new WeightedFairShareStrategy(0.2), dc, "P001", briefScenario(), stores);

        assertEquals(0, dc.getInventory().getQuantity("P001"));
        assertEquals(168, stores.get("S004").getInventory().getQuantity("P001"));
        assertEquals(5, engine.getBacklog().size());                      // all five partly unmet
    }
}