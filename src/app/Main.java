package app;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import allocation.Allocation;
import allocation.AllocationEngine;
import allocation.AllocationMetrics;
import allocation.AllocationStrategy;
import allocation.FcfsStrategy;
import allocation.ProportionalStrategy;
import allocation.WeightedFairShareStrategy;
import model.DistributionCenter;
import catalogue.InventoryManager;
import model.Priority;
import allocation.PriorityGreedyStrategy;
import model.Product;
import model.ReplenishmentRequest;
import model.Store;
import model.Supplier;
import queue.RequestHeap;

public class Main {

    public static void main(String[] args) {

        Supplier arla = new Supplier("SUP01", "Arla Foods", "orders@arla.com");
        Product milk = new Product("P001", "Milk", "Dairy", "SUP01");
        Store store1 = new Store("S001", "London Store", "London");
        DistributionCenter dc1 = new DistributionCenter("DC001", "Central Warehouse", "London");

        System.out.println(arla);
        System.out.println(store1);
        System.out.println(dc1);

        InventoryManager manager = new InventoryManager();
        System.out.println("\nAdd milk: " + manager.addProduct(milk));
        System.out.println("Add milk again (should be false): " + manager.addProduct(milk));
        System.out.println("Search P001: " + manager.searchProduct("P001"));

        // Stock now lives at each location
        dc1.getInventory().addStock("P001", 500);
        store1.getInventory().addStock("P001", 12);
        System.out.println("\nDC001 milk: " + dc1.getInventory().getQuantity("P001"));
        System.out.println("S001 milk:  " + store1.getInventory().getQuantity("P001"));

        // Move 100 units from DC to store
        if (dc1.getInventory().removeStock("P001", 100)) {
            store1.getInventory().addStock("P001", 100);
        }
        System.out.println("\nAfter transfer of 100:");
        System.out.println("DC001 milk: " + dc1.getInventory().getQuantity("P001"));
        System.out.println("S001 milk:  " + store1.getInventory().getQuantity("P001"));

        System.out.println("\nRemove 1000 from DC (should be false): "
                + dc1.getInventory().removeStock("P001", 1000));

        System.out.println("\nAll products:");
         for (Product p : manager.getAllProducts()) {
            System.out.println(p);
        }

        // ---- Replenishment requests ordered by urgency.
        LocalDateTime now = LocalDateTime.now();
        RequestHeap queue = new RequestHeap();

        ReplenishmentRequest r1 = new ReplenishmentRequest("S001", "P001", 50, 10, 10.0,
                Priority.NORMAL, now, now.plusHours(24));
        ReplenishmentRequest r2 = new ReplenishmentRequest("S002", "P001", 50, 50, 10.0,
                Priority.NORMAL, now, now.plusHours(72));
        ReplenishmentRequest r3 = new ReplenishmentRequest("S003", "P001", 50, 0, 10.0,
                Priority.NORMAL, now, now.plusHours(48));

        for (ReplenishmentRequest r : new ReplenishmentRequest[]{r1, r2, r3}) {
            r.updateScore(now);
            queue.insert(r);
        }

        System.out.println("\nProcessing requests by urgency:");
        while (!queue.isEmpty()) {
            System.out.println(queue.poll());
        }


        RequestHeap live = new RequestHeap();
        ReplenishmentRequest a = new ReplenishmentRequest("S001", "P001", 50, 10, 10.0,
                Priority.NORMAL, now, now.plusHours(24));
        ReplenishmentRequest b = new ReplenishmentRequest("S002", "P001", 50, 50, 10.0,
                Priority.NORMAL, now, now.plusHours(72));
        ReplenishmentRequest c = new ReplenishmentRequest("S003", "P001", 50, 0, 10.0,
                Priority.NORMAL, now, now.plusHours(48));
        for (ReplenishmentRequest r : new ReplenishmentRequest[]{a, b, c}) {
            r.updateScore(now);
            live.insert(r);
        }
        System.out.println("\nMost urgent now: " + live.peek());

        System.out.println("S002 escalated to CRITICAL: "
                + live.updatePriority(b.getRequestId(), Priority.CRITICAL, now));

        System.out.println("S003 cancels its request: " + live.remove(c.getRequestId()));
        System.out.println("Cancel again (should be null): " + live.remove(c.getRequestId()));

        System.out.println("Remaining requests in order:");
        while (!live.isEmpty()) {
            System.out.println(live.poll());
        }
        allocationDemo(now);
 
    }
        private static void allocationDemo(LocalDateTime now) {
        System.out.println("\n===== Allocation: DC has 500 units, 5 stores need 750 =====");

        AllocationStrategy[] strategies = {
                new FcfsStrategy(), new ProportionalStrategy(), new PriorityGreedyStrategy(),
                new WeightedFairShareStrategy(0.2)
        };

        for (AllocationStrategy strategy : strategies) {
            // Fresh data for every strategy so the comparison is fair
            DistributionCenter dc = new DistributionCenter("DC001", "Central Warehouse", "London");
            dc.getInventory().addStock("P001", 500);

            Map<String, Store> stores = new HashMap<>();
            for (String id : new String[]{"S001", "S002", "S003", "S004", "S005"}) {
                stores.put(id, new Store(id, "Store " + id, "London"));
            }

            List<ReplenishmentRequest> requests = new ArrayList<>();
            requests.add(new ReplenishmentRequest("S001", "P001", 200, 80, 20.0, Priority.NORMAL, now, now.plusHours(72)));
            requests.add(new ReplenishmentRequest("S002", "P001", 150, 5, 25.0, Priority.HIGH, now, now.plusHours(12)));
            requests.add(new ReplenishmentRequest("S003", "P001", 100, 40, 10.0, Priority.LOW, now, now.plusHours(96)));
            requests.add(new ReplenishmentRequest("S004", "P001", 200, 0, 30.0, Priority.CRITICAL, now, now.plusHours(6)));
            requests.add(new ReplenishmentRequest("S005", "P001", 100, 20, 15.0, Priority.NORMAL, now, now.plusHours(48)));
            for (ReplenishmentRequest r : requests) {
                r.updateScore(now);
            }

            AllocationEngine engine = new AllocationEngine();
            List<Allocation> plan = engine.run(strategy, dc, "P001", requests, stores);

            System.out.println("\n" + strategy.getName() + ":");
            for (Allocation a : plan) {
                System.out.println("  " + a);
            }
            System.out.println("  DC left: " + dc.getInventory().getQuantity("P001")
                    + " | waiting in backlog: " + engine.getBacklog().size() + " | " + AllocationMetrics.summary(plan));
        }
    }
}