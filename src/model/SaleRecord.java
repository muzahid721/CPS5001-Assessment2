package model;

import java.time.LocalDate;

// Units of one product sold at one store on one day.
public class SaleRecord {
    private final LocalDate date;
    private final String storeId;
    private final String productId;
    private final int units;

    public SaleRecord(LocalDate date, String storeId, String productId, int units) {
        this.date = date;
        this.storeId = storeId;
        this.productId = productId;
        this.units = units;
    }

    public LocalDate getDate() { return date; }
    public String getStoreId() { return storeId; }
    public String getProductId() { return productId; }
    public int getUnits() { return units; }

    @Override
    public String toString() {
        return date + " " + storeId + " " + productId + " x" + units;
    }
}