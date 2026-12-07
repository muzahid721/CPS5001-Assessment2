package allocation;
import java.util.List;


public final class AllocationMetrics {

    private AllocationMetrics() {

    }


    public static double urgencyWeightedFill(List<Allocation> plan) {
        double weighted = 0;
        double totalScore = 0;
        for (Allocation a : plan) {
            double s = a.getRequest().getScore();
            weighted += s * a.getFillRate();
            totalScore += s;
        }
        return totalScore == 0 ? 0 : weighted / totalScore;
    }

    public static double minFillRate(List<Allocation> plan) {
        double min = 1.0;
        for (Allocation a : plan) {
            min = Math.min(min, a.getFillRate());
        }
        return min;
    }

    public static double jainFairness(List<Allocation> plan) {
        double sum = 0;
        double sumSquares = 0;
        for (Allocation a : plan) {
            double x = a.getFillRate();
            sum += x;
            sumSquares += x * x;
        }
        return sumSquares == 0 ? 0 : (sum * sum) / (plan.size() * sumSquares);
    }

    public static int starved(List<Allocation> plan) {
        int count = 0;
        for (Allocation a : plan) {
            if (a.getAllocated() == 0 && a.getRequested() > 0) {
                count++;
            }
        }
        return count;
    }

    public static String summary(List<Allocation> plan) {
        return String.format("urgency-weighted fill %.2f | min fill %.0f%% | Jain fairness %.2f | starved %d",
                urgencyWeightedFill(plan), minFillRate(plan) * 100, jainFairness(plan), starved(plan));
    }
}