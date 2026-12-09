# CPS5001 Assessment 2: Supermarket Distribution and Stock Optimisation System

Author: Zahid Hossain (2415945)
Repository: https://github.com/muzahid721/CPS5001-Assessment2

A Java system that manages stock across distribution centres and stores, prioritises
replenishment requests, allocates limited stock between competing stores, searches and
ranks inventory, and analyses sales data to find demand patterns and emerging shortages.
Core data structures and algorithms (binary heap, merge sort, quick sort, allocation
strategies) are implemented from scratch and evaluated experimentally.

## Requirements

- Java 21 or newer (developed and tested with Java 25)
- JUnit 5 (included in `lib/`) for the unit tests only

## Project structure

```
src/
├── app/          Main (demonstrations), Benchmark (performance experiments)
├── model/        Product, Store, DistributionCenter, Supplier, Inventory,
│                 Priority, ReplenishmentRequest, SaleRecord
├── catalogue/    InventoryManager (product catalogue), DistributionNetwork
├── queue/        RequestHeap (indexed binary max-heap)
├── allocation/   AllocationStrategy + FCFS, Proportional, Priority greedy,
│                 Weighted fair share, AllocationEngine, AllocationMetrics
├── algorithms/   Sorting (merge sort, 3-way quick sort), Ranking
└── analysis/     SalesGenerator (simulated sales), DemandAnalyser
test/             JUnit 5 tests (15 tests)
docs/             Benchmark results (CSV), before and after optimisation
lib/              JUnit 5 console launcher
```

## How to run

### In VS Code or IntelliJ IDEA
- Open the project folder.
- Mark `src` as the source folder and `test` as the test folder
  (VS Code: right-click `test` → *Add Folder to Java Source Path*;
  IntelliJ: right-click `test` → *Mark Directory as → Test Sources Root*).
- Add `lib/junit-platform-console-standalone-1.14.5.jar` as a library for the tests.
- Run `app.Main` for the demonstrations.
- Run `app.Benchmark` for the experiments (takes 2–5 minutes; results are written to `docs/`).
- Run all tests from the Testing panel.

### From the command line (Windows PowerShell, project root)

```powershell
# Compile and run the demonstrations
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out app.Main

# Run the benchmark
java -cp out app.Benchmark

# Compile and run the unit tests
javac -d out -cp lib/junit-platform-console-standalone-1.14.5.jar (Get-ChildItem -Recurse src,test -Filter *.java).FullName
java -jar lib/junit-platform-console-standalone-1.14.5.jar execute --class-path out --scan-class-path
```

## What `Main` demonstrates

1. Inventory per location, stock transfer, duplicate and overdraw protection
2. Replenishment requests ordered by an urgency score using the heap
3. Dynamic changes: cancelling a request and escalating its priority
4. The brief's allocation example (500 units, 5 stores needing 750) with four strategies and metrics
5. Search and ranking: by category, below a stock threshold, distribution centres holding a product,
   products by demand, stores by replenishment need
6. Demand analysis on 179,779 simulated sales: top and bottom products, weekly pattern,
   spike detection (z-score), shortage risk, and automatic replenishment requests

## Key results

- Spike detection found 5 of 5 injected demand spikes with 0 false alarms.
- Below-threshold search with a TreeMap index was about 112 times faster than a full scan at 1,000,000 products.
- 3-way quick sort was about 4 times faster than `Collections.sort` on data with many duplicate values.
- Benchmarking revealed an O(n²) step in two allocation strategies; after optimisation to O(n log n)
  they became 68 and 376 times faster at 50,000 requests with identical results.
- All 15 unit tests pass.

## Version history

Developed with feature branches and pull requests. Tags mark milestones:

| Tag | Milestone |
|---|---|
| v0.1 | Inventory model |
| v0.2 | Priority-based replenishment queue |
| v0.3 | Stock allocation strategies |
| v0.4 | Search and ranking |
| v0.5 | Demand analysis |
| v0.6 | Benchmarks and allocation optimisation |
| v0.7 | Unit tests |
| v1.0 | Final submission |