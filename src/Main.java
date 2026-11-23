public class Main {

    public static void main(String[] args) {

        Product milk =
            new Product("P001", "Milk", "Dairy", 100);

        Store store1 =
            new Store("S001", "London Store", "London");

        DistributionCenter dc1 =
            new DistributionCenter(
                "DC001",
                "Central Warehouse",
                "London"
            );

        System.out.println(milk);
        System.out.println(store1);
        System.out.println(dc1);
    }
}
