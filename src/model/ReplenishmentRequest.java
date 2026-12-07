package model;
import java.time.Duration;
import java.time.LocalDateTime;


public class ReplenishmentRequest {
    private static int nextId = 1;

    private static final double W_PRIORITY = 10.0;
    private static final double W_COVER = 50.0;
    private static final double W_DEADLINE = 40.0;

    private final String requestId;
    private final String storeId;
    private final String productId;
    private int quantityRequired;
    private final int currentStock;
    private final double expectedDailyDemand;
    private Priority priority;
    private final LocalDateTime createdAt;
    private final LocalDateTime deadline;
    private double score;

    public ReplenishmentRequest(String storeId, String productId, int quantityRequired,
                                int currentStock, double expectedDailyDemand,
                                Priority priority, LocalDateTime createdAt, LocalDateTime deadline) {
        this.requestId = "R" + (nextId++);
        this.storeId = storeId;
        this.productId = productId;
        this.quantityRequired = quantityRequired;
        this.currentStock = currentStock;
        this.expectedDailyDemand = expectedDailyDemand;
        this.priority = priority;
        this.createdAt = createdAt;
        this.deadline = deadline;
    }

    public void updateScore(LocalDateTime now) {
        double daysOfCover = expectedDailyDemand > 0 ? currentStock / expectedDailyDemand : 999;
        double hoursLeft = Math.max(0, Duration.between(now, deadline).toHours());

        score = W_PRIORITY * priority.getWeight()
              + W_COVER * (1.0 / (daysOfCover + 1))
              + W_DEADLINE * (1.0 / (hoursLeft + 1));
    }

    public String getRequestId() { return requestId; }
    public String getStoreId() { return storeId; }
    public String getProductId() { return productId; }
    public int getQuantityRequired() { return quantityRequired; }
    public void setQuantityRequired(int q) { this.quantityRequired = q; }
    public int getCurrentStock() { return currentStock; }
    public double getExpectedDailyDemand() { return expectedDailyDemand; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority p) { this.priority = p; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeadline() { return deadline; }
    public double getScore() { return score; }

    @Override
    public String toString() {
        return String.format("%s [%s] %s x%d, stock %d, %s, score %.1f",
                requestId, storeId, productId, quantityRequired, currentStock, priority, score);
    }
}