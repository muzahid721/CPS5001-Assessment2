package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import algorithms.Sorting;
import allocation.Allocation;
import allocation.AllocationMetrics;
import allocation.AllocationStrategy;
import allocation.FcfsStrategy;
import allocation.PriorityGreedyStrategy;
import allocation.ProportionalStrategy;
import allocation.WeightedFairShareStrategy;
import analysis.DemandAnalyser;
import analysis.SalesGenerator;
import model.Inventory;
import model.Priority;
import model.ReplenishmentRequest;
import model.SaleRecord;
import queue.RequestHeap;


public class Benchmark {
    private static final int WARMUP = 2;
    private static final int REPEATS = 5;
    private static final List<String> TIMES = new ArrayList<>();
    private static final List<String> QUALITY = new ArrayList<>();
    private static volatile long sink;   // results go here so the JIT cannot skip "unused" work

    public static void main(String[] args) throws IOException {
        System.out.println("Java " + System.getProperty("java.version") + ", "
                + Runtime.getRuntime().availableProcessors() + " cores, max heap "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB");
        TIMES.add("experiment,method,n,mean_ms,std_ms");
        QUALITY.add("strategy,n,urgency_weighted_fill,min_fill,jain_fairness,starved");

        sorting();
        priorityQueue();
        stockIndex();
        allocation();
        demandAnalysis();

        Path dir = Paths.get("docs");
        Files.createDirectories(dir);
        Files.write(dir.resolve("benchmark-times.csv"), TIMES);
        Files.write(dir.resolve("allocation-quality.csv"), QUALITY);
        System.out.println("\nSaved results to " + dir.toAbsolutePath());
    }

    // ---------------- timing helpers ----------------

    private static double[] time(Runnable task) {
        for (int i = 0; i < WARMUP; i++) {
            task.run();
        }
        double[] t = new double[REPEATS];
        for (int i = 0; i < REPEATS; i++) {
            long start = System.nanoTime();
            task.run();
            t[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        double mean = 0;
        for (double x : t) {
            mean += x;
        }
        mean /= REPEATS;
        double variance = 0;
        for (double x : t) {
            variance += (x - mean) * (x - mean);
        }
        return new double[]{mean, Math.sqrt(variance / (REPEATS - 1))};
    }

    private static void record(String experiment, String method, int n, double[] r) {
        System.out.printf(Locale.UK, "  %-32s n=%,10d  %11.3f ms  (sd %.3f)%n", method, n, r[0], r[1]);
        TIMES.add(String.format(Locale.UK, "%s,%s,%d,%.4f,%.4f", experiment, method, n, r[0], r[1]));
    }

    // 1. sorting

    private static void sorting() {
        System.out.println("\n== 1. Sorting: own merge sort, own 3-way quick sort, Collections.sort ==");
        for (int n : new int[]{1_000, 10_000, 100_000, 1_000_000}) {
            List<Integer> random = randomInts(n, n, 1);
            List<Integer> alreadySorted = new ArrayList<>(random);
            Collections.sort(alreadySorted);
            List<Integer> duplicates = randomInts(n, 10, 2);          // only 10 distinct values
            sortCase("sort-random", n, random);
            sortCase("sort-already-sorted", n, alreadySorted);
            sortCase("sort-many-duplicates", n, duplicates);
        }
    }

    private static void sortCase(String experiment, int n, List<Integer> data) {
        record(experiment, "merge sort", n, time(() -> {
            List<Integer> copy = new ArrayList<>(data);
            Sorting.mergeSort(copy, Comparator.naturalOrder());
            sink += copy.get(0);
        }));
        record(experiment, "quick sort (3-way)", n, time(() -> {
            List<Integer> copy = new ArrayList<>(data);
            Sorting.quickSort(copy, Comparator.naturalOrder());
            sink += copy.get(0);
        }));
        record(experiment, "Collections.sort", n, time(() -> {
            List<Integer> copy = new ArrayList<>(data);
            copy.sort(null);
            sink += copy.get(0);
        }));
    }

    private static List<Integer> randomInts(int n, int bound, long seed) {
        Random r = new Random(seed);
        List<Integer> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            list.add(r.nextInt(bound));
        }
        return list;
    }

    // 2. priority queue
    private static void priorityQueue() {
        System.out.println("\n== 2. Priority queue: n inserts, then n polls ==");
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 9, 0);
        for (int n : new int[]{1_000, 5_000, 10_000, 20_000, 100_000, 1_000_000}) {
            List<ReplenishmentRequest> requests = randomRequests(n, now, 3);
            record("queue", "indexed binary heap", n, time(() -> {
                RequestHeap heap = new RequestHeap();
                for (ReplenishmentRequest r : requests) {
                    heap.insert(r);
                }
                while (!heap.isEmpty()) {
                    sink += heap.poll().getQuantityRequired();
                }
            }));
            if (n <= 20_000) {                                        // O(n^2) baselines: too slow beyond this
                record("queue", "sorted list (binary insert)", n, time(() -> sortedListQueue(requests)));
                record("queue", "unsorted list (scan on poll)", n, time(() -> unsortedListQueue(requests)));
            }
        }
    }

    private static void sortedListQueue(List<ReplenishmentRequest> requests) {
        List<ReplenishmentRequest> list = new ArrayList<>();
        for (ReplenishmentRequest r : requests) {
            int lo = 0;
            int hi = list.size();
            while (lo < hi) {                                         // binary search for the position
                int mid = (lo + hi) >>> 1;
                if (list.get(mid).getScore() < r.getScore()) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            list.add(lo, r);
        }
        while (!list.isEmpty()) {
            sink += list.remove(list.size() - 1).getQuantityRequired();
        }
    }


    private static void unsortedListQueue(List<ReplenishmentRequest> requests) {
        List<ReplenishmentRequest> list = new ArrayList<>(requests);
        while (!list.isEmpty()) {
            int best = 0;
            for (int i = 1; i < list.size(); i++) {
                if (list.get(i).getScore() > list.get(best).getScore()) {
                    best = i;
                }
            }
            sink += list.get(best).getQuantityRequired();
            list.set(best, list.get(list.size() - 1));                // O(1) removal by swapping with the last
            list.remove(list.size() - 1);
        }
    }

    private static List<ReplenishmentRequest> randomRequests(int n, LocalDateTime now, long seed) {
        Random r = new Random(seed);
        Priority[] priorities = Priority.values();
        List<ReplenishmentRequest> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            ReplenishmentRequest req = new ReplenishmentRequest(
                    "S" + r.nextInt(500), "P" + r.nextInt(5000),
                    10 + r.nextInt(190), r.nextInt(200), 1 + r.nextInt(50),
                    priorities[r.nextInt(priorities.length)], now, now.plusHours(1 + r.nextInt(96)));
            req.updateScore(now);
            list.add(req);
        }
        return list;
    }

    // 3. stock index

    private static void stockIndex() {
        System.out.println("\n== 3. Stock index: below-threshold queries and update cost ==");
        for (int n : new int[]{1_000, 10_000, 100_000, 1_000_000}) {
            Random r = new Random(4);
            String[] ids = new String[n];
            Inventory inventory = new Inventory();
            Map<String, Integer> plain = new HashMap<>();
            for (int i = 0; i < n; i++) {
                ids[i] = "P" + i;
                int qty = 1 + r.nextInt(1000);
                inventory.addStock(ids[i], qty);
                plain.put(ids[i], qty);
            }
            int threshold = 10;                                       // about 1% of products

            record("below-threshold-x100", "TreeMap index (headMap)", n, time(() -> {
                for (int q = 0; q < 100; q++) {
                    sink += inventory.getProductsBelow(threshold).size();
                }
            }));
            record("below-threshold-x100", "linear scan (no index)", n, time(() -> {
                for (int q = 0; q < 100; q++) {
                    List<String> result = new ArrayList<>();
                    for (Map.Entry<String, Integer> e : plain.entrySet()) {
                        if (e.getValue() < threshold) {
                            result.add(e.getKey());
                        }
                    }
                    sink += result.size();
                }
            }));

            Random u = new Random(5);
            int[] picks = new int[100_000];
            for (int i = 0; i < picks.length; i++) {
                picks[i] = u.nextInt(n);
            }
            record("stock-update-x100k", "Inventory (HashMap + TreeMap)", n, time(() -> {
                for (int p : picks) {
                    inventory.addStock(ids[p], 5);
                    inventory.removeStock(ids[p], 5);
                }
            }));
            record("stock-update-x100k", "HashMap only", n, time(() -> {
                for (int p : picks) {
                    plain.merge(ids[p], 5, Integer::sum);
                    plain.merge(ids[p], -5, Integer::sum);
                }
            }));
        }
    }

    //  4. allocation 

    private static void allocation() {
        System.out.println("\n== 4. Allocation strategies: time and quality as requests grow ==");
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 9, 0);
        AllocationStrategy[] strategies = {
                new FcfsStrategy(), new ProportionalStrategy(),
                new PriorityGreedyStrategy(), new WeightedFairShareStrategy(0.2)
        };
        for (int n : new int[]{100, 1_000, 10_000, 50_000}) {
            List<ReplenishmentRequest> requests = randomRequests(n, now, 5);
            long total = 0;
            for (ReplenishmentRequest r : requests) {
                total += r.getQuantityRequired();
            }
            int available = (int) (total * 2 / 3);                    // stock covers two thirds of demand

            for (AllocationStrategy s : strategies) {
                record("allocation", s.getName(), n, time(() -> sink += s.allocate(available, requests).size()));
                List<Allocation> plan = s.allocate(available, requests);
                QUALITY.add(String.format(Locale.UK, "%s,%d,%.4f,%.4f,%.4f,%d", s.getName(), n,
                        AllocationMetrics.urgencyWeightedFill(plan), AllocationMetrics.minFillRate(plan),
                        AllocationMetrics.jainFairness(plan), AllocationMetrics.starved(plan)));
                System.out.println("      " + AllocationMetrics.summary(plan));
            }
        }
    }

    // 5. demand analysis 

    private static void demandAnalysis() {
        System.out.println("\n== 5. Demand analysis: one-pass aggregation and spike detection ==");
        LocalDate start = LocalDate.of(2026, 9, 1);
        for (int stores : new int[]{2, 20, 200}) {
            List<SaleRecord> sales = new SalesGenerator(7).generate(stores, 100, 90, start, 5);
            int n = sales.size();
            record("demand", "build aggregates (one pass)", n,
                    time(() -> sink += new DemandAnalyser(sales, start, 90).topProducts(1).size()));
            DemandAnalyser analyser = new DemandAnalyser(sales, start, 90);
            record("demand", "z-score spike detection", n,
                    time(() -> sink += analyser.detectSpikes(7, 3.0).size()));
        }
    }
}