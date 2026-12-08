package app;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import algorithms.Ranking;
import algorithms.Sorting;
import catalogue.DistributionNetwork;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;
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
import analysis.DemandAnalyser;
import analysis.SalesGenerator;
import model.SaleRecord;
import java.time.DayOfWeek;
import java.time.LocalDate;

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

        searchDemo();

        demandDemo();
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
        private static void searchDemo() {
        System.out.println("\n===== Search and ranking =====");

        // Category search
        InventoryManager catalogue = new InventoryManager();
        catalogue.addProduct(new Product("P001", "Milk", "Dairy", "SUP01"));
        catalogue.addProduct(new Product("P002", "Cheese", "Dairy", "SUP01"));
        catalogue.addProduct(new Product("P003", "Bread", "Bakery", "SUP02"));
        catalogue.addProduct(new Product("P004", "Apples", "Produce", "SUP03"));
        catalogue.addProduct(new Product("P005", "Yogurt", "Dairy", "SUP01"));
        System.out.println("Dairy products: " + catalogue.findByCategory("Dairy"));

        // Which DCs hold a product
        DistributionNetwork network = new DistributionNetwork();
        DistributionCenter north = new DistributionCenter("DC001", "North Hub", "Leeds");
        DistributionCenter south = new DistributionCenter("DC002", "South Hub", "Croydon");
        DistributionCenter west = new DistributionCenter("DC003", "West Hub", "Bristol");
        network.addCentre(north);
        network.addCentre(south);
        network.addCentre(west);
        north.getInventory().addStock("P001", 300);
        south.getInventory().addStock("P001", 800);
        west.getInventory().addStock("P003", 200);
        System.out.println("DCs holding milk (most stock first): " + network.findCentresHolding("P001"));

        // Below-threshold search, before and after a delivery
        Store shop = new Store("S010", "Camden Store", "London");
        network.addStore(shop);
        shop.getInventory().addStock("P001", 5);
        shop.getInventory().addStock("P002", 40);
        shop.getInventory().addStock("P003", 12);
        shop.getInventory().addStock("P004", 3);
        System.out.println("S010 products below 15 units: " + shop.getInventory().getProductsBelow(15));
        shop.getInventory().addStock("P004", 50);                    // apples delivery arrives
        System.out.println("After apples delivery: " + shop.getInventory().getProductsBelow(15));

        // Ranking products by demand
        Map<String, Integer> unitsSold = new HashMap<>();
        unitsSold.put("P001", 950);
        unitsSold.put("P002", 120);
        unitsSold.put("P003", 610);
        unitsSold.put("P004", 340);
        unitsSold.put("P005", 120);
        List<Map.Entry<String, Integer>> byDemand = Ranking.productsByDemand(unitsSold);
        System.out.println("Products by demand: " + byDemand);
        System.out.println("Top 3: " + Ranking.topK(byDemand, 3));

        // Stores with the greatest replenishment requirement
        LocalDateTime now = LocalDateTime.now();
        List<ReplenishmentRequest> pending = new ArrayList<>();
        pending.add(new ReplenishmentRequest("S001", "P001", 120, 10, 20, Priority.HIGH, now, now.plusHours(24)));
        pending.add(new ReplenishmentRequest("S002", "P003", 60, 5, 10, Priority.NORMAL, now, now.plusHours(48)));
        pending.add(new ReplenishmentRequest("S001", "P004", 90, 0, 15, Priority.CRITICAL, now, now.plusHours(12)));
        pending.add(new ReplenishmentRequest("S003", "P002", 30, 8, 5, Priority.LOW, now, now.plusHours(72)));
        System.out.println("Stores by total requirement: " + Ranking.storesByRequirement(pending));

        // Correctness check: own sorts vs Java's built-in sort on 10,000 random numbers
        Random rnd = new Random(1);
        List<Integer> data = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            data.add(rnd.nextInt(1000));                             // many duplicates on purpose
        }
        List<Integer> expected = new ArrayList<>(data);
        Collections.sort(expected);
        List<Integer> merged = new ArrayList<>(data);
        Sorting.mergeSort(merged, Comparator.naturalOrder());
        List<Integer> quick = new ArrayList<>(data);
        Sorting.quickSort(quick, Comparator.naturalOrder());
        System.out.println("Merge sort correct: " + merged.equals(expected)
                + " | Quick sort correct: " + quick.equals(expected));
    }
        private static void demandDemo() {
        System.out.println("\n===== Demand analysis (simulated: 90 days, 20 stores, 100 products) =====");
        LocalDate start = LocalDate.of(2026, 9, 1);
        int days = 90;
        SalesGenerator generator = new SalesGenerator(7);
        List<SaleRecord> sales = generator.generate(20, 100, days, start, 5);
        System.out.println("Sales records: " + sales.size());

        DemandAnalyser analyser = new DemandAnalyser(sales, start, days);
        System.out.println("Top 5 products:    " + analyser.topProducts(5));
        System.out.println("Bottom 5 products: " + analyser.bottomProducts(5));
        System.out.println("Consistently high-demand stores (above median in 90% of weeks): "
                + analyser.consistentlyHighStores(0.9));

        System.out.println("Weekday demand index (1.00 = average day):");
        for (Map.Entry<DayOfWeek, Double> e : analyser.weekdayIndex().entrySet()) {
            System.out.printf("  %-9s %.2f%n", e.getKey(), e.getValue());
        }

        // Spike detection, checked against the spikes the generator injected
        List<String> spikes = analyser.detectSpikes(7, 3.0);
        int found = 0;
        for (String s : spikes) {
            if (generator.getInjectedSpikes().contains(s)) {
                found++;
            }
        }
        System.out.println("Spikes detected (last 7 days, z > 3): " + spikes);
        System.out.println("Injected: " + generator.getInjectedSpikes().size()
                + " | correctly found: " + found + " | false alarms: " + (spikes.size() - found));

        // Shortage risk: give every store some current stock, compare with recent demand
        Random rnd = new Random(3);
        Map<String, Store> stores = new HashMap<>();
        for (int s = 1; s <= 20; s++) {
            Store store = new Store(String.format("S%03d", s), "Store " + s, "UK");
            for (int p = 1; p <= 100; p++) {
                store.getInventory().addStock(String.format("P%04d", p), rnd.nextInt(120));
            }
            stores.put(store.getStoreId(), store);
        }
        List<Map.Entry<String, Double>> risks = analyser.shortageRisks(stores, 14, 2.0);
        System.out.println("Store-products with under 2 days of cover: " + risks.size());
        System.out.println("Most urgent 5:");
        for (Map.Entry<String, Double> r : Ranking.topK(risks, 5)) {
            System.out.printf("  %s  %.1f days left%n", r.getKey(), r.getValue());
        }

        Map<String, Integer> risksByStore = new HashMap<>();
        for (Map.Entry<String, Double> r : risks) {
            risksByStore.merge(r.getKey().split("\\|")[0], 1, Integer::sum);
        }
        System.out.println("Locations with most shortages: "
                + Ranking.topK(Ranking.productsByDemand(risksByStore), 3));

        // Close the loop: turn the 5 most urgent risks into replenishment requests
        LocalDateTime now = LocalDateTime.now();
        RequestHeap queue = new RequestHeap();
        for (Map.Entry<String, Double> risk : Ranking.topK(risks, 5)) {
            String[] parts = risk.getKey().split("\\|");
            double rate = analyser.recentDailyDemand(parts[0], parts[1], 14);
            int stock = stores.get(parts[0]).getInventory().getQuantity(parts[1]);
            int need = (int) Math.ceil(rate * 7) - stock;               // top up to one week of cover
            Priority priority = risk.getValue() < 1 ? Priority.CRITICAL : Priority.HIGH;
            ReplenishmentRequest r = new ReplenishmentRequest(parts[0], parts[1], need, stock, rate,
                    priority, now, now.plusHours(24));
            r.updateScore(now);
            queue.insert(r);
        }
        System.out.println("Auto-generated replenishment requests, most urgent first:");
        while (!queue.isEmpty()) {
            System.out.println("  " + queue.poll());
        }
    }
}