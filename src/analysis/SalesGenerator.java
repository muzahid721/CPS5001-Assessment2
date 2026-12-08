package analysis;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import model.SaleRecord;


// Repeatable simulated sales history: a few best-sellers and many slow movers,
// busier flagship stores, a weekly pattern (busier at weekends) and a few
//injected demand spikes in the final week, so spike detection can be checked.

public class SalesGenerator {
    // Demand multiplier for Monday .. Sunday
    private static final double[] WEEKDAY_FACTOR = {0.85, 0.85, 0.90, 0.95, 1.15, 1.45, 1.25};
    private static final int SPIKE_DAYS = 7;
    private static final double SPIKE_FACTOR = 4.0;

    private final Random random;
    private final Set<String> injectedSpikes = new HashSet<>();   // "storeId|productId"

    public SalesGenerator(long seed) {
        this.random = new Random(seed);
    }

    public List<SaleRecord> generate(int stores, int products, int days, LocalDate start, int spikes) {
        // Skewed product popularity: most products sell little, a few sell a lot
        double[] productBase = new double[products];
        for (int p = 0; p < products; p++) {
            productBase[p] = 1 + 30 * Math.pow(random.nextDouble(), 3);
        }

        // Store size: the first 10% are big flagship stores
        double[] storeSize = new double[stores];
        int flagships = Math.max(1, stores / 10);
        for (int s = 0; s < stores; s++) {
            storeSize[s] = s < flagships ? 1.8 : 0.6 + random.nextDouble() * 0.8;
        }

        // Pick store-product pairs for a sudden spike in the final week
        boolean[][] spike = new boolean[stores][products];
        while (injectedSpikes.size() < spikes) {
            int s = random.nextInt(stores);
            int p = random.nextInt(products);
            if (productBase[p] >= 3 && !spike[s][p]) {          // only products with visible sales
                spike[s][p] = true;
                injectedSpikes.add(storeId(s) + "|" + productId(p));
            }
        }

        List<SaleRecord> sales = new ArrayList<>();
        for (int d = 0; d < days; d++) {
            LocalDate date = start.plusDays(d);
            double weekday = WEEKDAY_FACTOR[date.getDayOfWeek().getValue() - 1];
            for (int s = 0; s < stores; s++) {
                for (int p = 0; p < products; p++) {
                    double mean = productBase[p] * storeSize[s] * weekday;
                    if (spike[s][p] && d >= days - SPIKE_DAYS) {
                        mean *= SPIKE_FACTOR;
                    }
                    int units = (int) Math.round(mean * (1 + 0.15 * random.nextGaussian()));   // +-15% noise
                    if (units > 0) {
                        sales.add(new SaleRecord(date, storeId(s), productId(p), units));
                    }
                }
            }
        }
        return sales;
    }

    // The spikes that were deliberately injected (ground truth for checking detection). 
    public Set<String> getInjectedSpikes() {
        return injectedSpikes;
    }

    private static String storeId(int s) {
        return String.format("S%03d", s + 1);
    }

    private static String productId(int p) {
        return String.format("P%04d", p + 1);
    }
}