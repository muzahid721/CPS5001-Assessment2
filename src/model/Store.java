package model;
public class Store {
    private String storeId;
    private String storeName;
    private String location;

    private final Inventory inventory = new Inventory();

    public Inventory getInventory() {
        return inventory;
    }

    public Store(String storeId, String storeName, String location) {
        this.storeId = storeId;
        this.storeName = storeName;
        this.location = location;
    }

     public String getStoreId() {
        return storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getLocation() {
        return location;
    }
    @Override
    public String toString() {
        return storeId + " - " + storeName + " (" + location + ")";
    }
}