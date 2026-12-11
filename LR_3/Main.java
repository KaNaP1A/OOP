import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Product milk = new Product(1, "Молоко", 120);
        Product bread = new Product(2, "Хлеб", 60);
        Supplier supplier = new Supplier("Поставщик");
        supplier.addStock(milk, 20);
        supplier.addStock(bread, 10);

        Warehouse central = new Warehouse("Центральный склад", new Address(10, 10), 8, 22);
        Warehouse north = new Warehouse("Северный склад", new Address(30, 30), 0, 0);
        Map<Product, Integer> supply = new LinkedHashMap<Product, Integer>();
        supply.put(milk, 10);
        supply.put(bread, 5);
        central.orderFrom(supplier, supply);
        north.orderFrom(supplier, supply);

        long start = 10 * 3600;
        DeliveryService service = new DeliveryService(start, 0.1, Math::random);
        service.addWarehouse(central);
        service.addWarehouse(north);
        new Picker("Анна").startShift(central, start, 8);
        new Courier("Иван").startShift(central, start, 8);
        new Picker("Олег").startShift(north, start, 8);
        new Courier("Мария").startShift(north, start, 8);

        Customer customer = service.registerCustomer("Алексей", new Address(13, 14));
        Map<Product, Integer> products = new LinkedHashMap<Product, Integer>();
        products.put(milk, 2);
        products.put(bread, 1);
        Scanner scanner = new Scanner(System.in);
        Order order = customer.createOrder(service, products, missing -> {
            System.out.println("Некоторых товаров нет в наличии:");
            for (Map.Entry<Product, Integer> entry : missing.entrySet()) {
                System.out.println(entry.getKey().getName() + ": " + entry.getValue());
            }
            System.out.print("Оформить заказ без них? (да/нет): ");
            return scanner.nextLine().trim().equalsIgnoreCase("да");
        });

        if (order != null) {
            System.out.println("Склад: " + order.getWarehouse().getName());
            System.out.println("Сборщик: " + order.getPicker().getName());
            System.out.println("Курьер: " + order.getCourier().getName());
            System.out.println("Стоимость: " + order.getTotal() + " руб.");
            System.out.println("Ожидаемое время доставки: " + (order.getDeliveryTime() - start) + " сек.");
            System.out.println("Статус: " + order.getStatus(service.getTime()));
            service.advanceTime(order.getDeliveryTime() - service.getTime());
            System.out.println("Статус: " + order.getStatus(service.getTime()));
        }
    }
}
