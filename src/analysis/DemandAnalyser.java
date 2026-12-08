package analysis;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import algorithms.Ranking;
import algorithms.Sorting;
import model.SaleRecord;
import model.Store;


public class DemandAnalyser {
    private final LocalDate start;
    private final int days;
    private final int weeks;

    private final Map<String, Integer> unitsByProduct = new HashMap<>();
    private final Map<String, long[]> unitsByStoreWeek = new HashMap<>();   // store -> units per week
    private final long[] unitsByWeekday = new long[7];                      // Monday .. Sunday
    private final Map<String, int[]> dailySeries = new HashMap<>();         // "store|product" -> units per day

    public DemandAnalyser(List<SaleRecord> sales, LocalDate start, int days) {
        this.start = start;
        this.days = days;
        this.weeks = days / 7;                                              // full weeks only

        for (SaleRecord r : sales) {
            int day = (int) ChronoUnit.DAYS.between(start, r.getDate());
            int units = r.getUnits();

            unitsByProduct.merge(r.getProductId(), units, Integer::sum);
            unitsByWeekday[r.getDate().getDayOfWeek().getValue() - 1] += units;
            if (day / 7 < weeks) {
                unitsByStoreWeek.computeIfAbsent(r.getStoreId(), k -> new long[weeks])[day / 7] += units;
            }
            dailySeries.computeIfAbsent(r.getStoreId() + "|" + r.getProductId(), k -> new int[days])[day] += units;
        }
    }

    /** Highest-demand products (best-sellers). Merge sort descending O(P log P). */
    public List<Map.Entry<String, Integer>> topProducts(int k) {
        return Ranking.topK(Ranking.productsByDemand(unitsByProduct), k);
    }


    public List<Map.Entry<String, Integer>> bottomProducts(int k) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(unitsByProduct.entrySet());
        Sorting.mergeSort(list, Map.Entry.comparingByValue());
        return Ranking.topK(list, k);
    }


    public List<String> consistentlyHighStores(double share) {
        Map<String, Integer> weeksAbove = new HashMap<>();
        for (int w = 0; w < weeks; w++) {
            List<Long> totals = new ArrayList<>();
            for (long[] storeWeeks : unitsByStoreWeek.values()) {
                totals.add(storeWeeks[w]);
            }
            Sorting.quickSort(totals, Comparator.naturalOrder());
            long median = totals.get(totals.size() / 2);
            for (Map.Entry<String, long[]> e : unitsByStoreWeek.entrySet()) {
                if (e.getValue()[w] > median) {
                    weeksAbove.merge(e.getKey(), 1, Integer::sum);
                }
            }
        }
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> e : weeksAbove.entrySet()) {
            if (e.getValue() >= share * weeks) {
                result.add(e.getKey());
            }
        }
        Sorting.mergeSort(result, Comparator.naturalOrder());
        return result;
    }

    public Map<DayOfWeek, Double> weekdayIndex() {
        int[] count = new int[7];                                           // how many Mondays, Tuesdays ...
        for (int d = 0; d < days; d++) {
            count[start.plusDays(d).getDayOfWeek().getValue() - 1]++;
        }
        double[] perDay = new double[7];
        double sum = 0;
        for (int i = 0; i < 7; i++) {
            perDay[i] = count[i] == 0 ? 0 : (double) unitsByWeekday[i] / count[i];
            sum += perDay[i];
        }
        double average = sum / 7;
        Map<DayOfWeek, Double> index = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            index.put(DayOfWeek.of(i + 1), perDay[i] / average);
        }
        return index;
    }


    public List<String> detectSpikes(int recentDays, double zThreshold) {
        int baseDays = days - recentDays;
        List<String> flagged = new ArrayList<>();
        for (Map.Entry<String, int[]> e : dailySeries.entrySet()) {
            int[] series = e.getValue();

            double mean = 0;
            for (int d = 0; d < baseDays; d++) {
                mean += series[d];
            }
            mean /= baseDays;

            double variance = 0;
            for (int d = 0; d < baseDays; d++) {
                variance += (series[d] - mean) * (series[d] - mean);
            }
            double std = Math.sqrt(variance / baseDays);

            double recent = 0;
            for (int d = baseDays; d < days; d++) {
                recent += series[d];
            }
            recent /= recentDays;

            if (std > 0 && (recent - mean) / std > zThreshold) {
                flagged.add(e.getKey());
            }
        }
        Sorting.mergeSort(flagged, Comparator.naturalOrder());
        return flagged;
    }

    public double recentDailyDemand(String storeId, String productId, int window) {
        int[] series = dailySeries.get(storeId + "|" + productId);
        if (series == null) {
            return 0;
        }
        double sum = 0;
        for (int d = days - window; d < days; d++) {
            sum += series[d];
        }
        return sum / window;
    }

    public List<Map.Entry<String, Double>> shortageRisks(Map<String, Store> stores, int window, double maxDays) {
        List<Map.Entry<String, Double>> risks = new ArrayList<>();
        for (String key : dailySeries.keySet()) {
            String[] parts = key.split("\\|");
            Store store = stores.get(parts[0]);
            if (store == null) {
                continue;
            }
            double rate = recentDailyDemand(parts[0], parts[1], window);
            if (rate <= 0) {
                continue;
            }
            double cover = store.getInventory().getQuantity(parts[1]) / rate;
            if (cover < maxDays) {
                risks.add(new AbstractMap.SimpleEntry<>(key, cover));
            }
        }
        Sorting.mergeSort(risks, Map.Entry.comparingByValue());
        return risks;
    }
}