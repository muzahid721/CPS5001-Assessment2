public class Main {

    public static void main(String[] args) {

        Product milk =
                new Product("P001", "Milk", "Dairy", 100);

        Store store1 =
                new Store("S001", "London Store", "London");

        DistributionCenter dc1 =
                new DistributionCenter("DC001", "Central Warehouse", "London");

        System.out.println(milk);
        System.out.println(store1);
        System.out.println(dc1);

        InventoryManager manager = new InventoryManager();

        manager.addProduct(milk);

        System.out.println("\nSearch Result:");
        System.out.println(manager.searchProduct("P001"));

        manager.updateStock("P001", 200);

        System.out.println("\nAll Products:");
        manager.displayProducts();
    }
}