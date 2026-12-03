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
    }
}