package model;
public class DistributionCenter {

    private String centerId;
    private String centerName;
    private String location;

    private final Inventory inventory = new Inventory();

    public Inventory getInventory() {
        return inventory;
    }

    public DistributionCenter(String centerId, String centerName, String location) {
        this.centerId = centerId;
        this.centerName = centerName;
        this.location = location;
    }

    public String getCenterId() {
        return centerId;
    }

    public String getCenterName() {
        return centerName;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return centerId + " - " + centerName + " (" + location + ")";
    }
}