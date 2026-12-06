import java.time.LocalDateTime;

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
 
    }
}