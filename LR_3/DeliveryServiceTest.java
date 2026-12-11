import java.util.HashMap;
import java.util.Map;

public final class DeliveryServiceTest {
    private static Map<Product, Integer> products(Product product, int quantity) {
        Map<Product, Integer> products = new HashMap<Product, Integer>();
        products.put(product, quantity);
        return products;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Product milk = new Product(1, "Молоко", 100);
        Product bread = new Product(2, "Хлеб", 50);
        Supplier supplier = new Supplier("Поставщик");
        supplier.addStock(milk, 5);
        supplier.addStock(bread, 4);
        Warehouse near = new Warehouse("Ближний", new Address(1, 1), 8, 20);
        Warehouse far = new Warehouse("Дальний", new Address(20, 20), 0, 0);
        near.orderFrom(supplier, products(milk, 3));
        far.orderFrom(supplier, products(milk, 5));
        near.orderFrom(supplier, products(bread, 2));
        check(near.getStock(milk) == 3 && far.getStock(milk) == 2, "Поставка остатка");
        check(supplier.getStock(milk) == 0, "Остаток поставщика");

        long start = 10 * 3600;
        DeliveryService service = new DeliveryService(start, 0, () -> 0.5);
        service.addWarehouse(near);
        service.addWarehouse(far);
        Picker picker = new Picker("Сборщик");
        Courier courier = new Courier("Курьер");
        picker.startShift(near, start, 2);
        courier.startShift(near, start, 2);
        new Picker("Сборщик 2").startShift(far, start, 2);
        new Courier("Курьер 2").startShift(far, start, 2);
        Customer customer = service.registerCustomer("Покупатель", new Address(4, 5));

        Map<Product, Integer> request = products(milk, 4);
        request.put(bread, 1);
        Order cancelled = customer.createOrder(service, request, missing -> {
            check(missing.get(milk) == 1, "Клиент видит недостающие товары");
            return false;
        });
        check(cancelled == null && near.getStock(milk) == 3, "Отказ не меняет остатки");

        Order first = customer.createOrder(service, request, missing -> true);
        check(first != null && first.getWarehouse() == near, "Выбран ближайший доступный склад");
        check(first.getProducts().get(milk) == 3 && first.getProducts().get(bread) == 1, "Частичный заказ");
        check(first.getTotal() == 350 && near.getStock(milk) == 0, "Стоимость и списание");
        check(first.getPickupTime() == start + 90, "Сборка двух видов товара");
        check(first.getDeliveryTime() == start + 90 + 60 + 150 + 60, "Время доставки");
        check(first.getReturnTime() == first.getDeliveryTime() + 150, "Время возврата");
        check(first.getStatus(start).equals("Собирается"), "Заказ собирается");
        check(first.getStatus(first.getDeliveryTime()).equals("Доставлен"), "Заказ доставлен");
        Order second = customer.createOrder(service, products(bread, 1), missing -> true);
        check(second != null && second.getPickupTime() >= first.getReturnTime(), "Курьер занят до возвращения");
        service.advanceTime(7200);
        check(picker.getBalance() == 600 && courier.getBalance() == 600, "Оплата смены");
        courier.startShift(near, service.getTime(), 1);
        service.advanceTime(3600);
        check(courier.getBalance() == 900, "Повторная смена");

        Warehouse closed = new Warehouse("Закрытый", new Address(1, 1), 8, 9);
        Warehouse open = new Warehouse("Открытый", new Address(3, 3), 0, 0);
        supplier.addStock(milk, 2);
        closed.orderFrom(supplier, products(milk, 1));
        open.orderFrom(supplier, products(milk, 1));
        DeliveryService other = new DeliveryService(start, 1, () -> 0.5);
        other.addWarehouse(closed);
        other.addWarehouse(open);
        new Picker("Сборщик 3").startShift(closed, start, 1);
        new Courier("Курьер 3").startShift(closed, start, 1);
        new Picker("Сборщик 4").startShift(open, start, 1);
        Courier absent = new Courier("Курьер 4");
        absent.startShift(open, start, 1);
        Customer another = other.registerCustomer("Другой покупатель", new Address(3, 4));
        Order noShow = another.createOrder(other, products(milk, 1), missing -> true);
        check(noShow != null && noShow.getWarehouse() == open, "Закрытый склад не выбран");
        other.advanceTime(noShow.getReturnTime() - start);
        check(absent.getBalance() == -300, "Штраф за невыход");
        other.advanceTime(3600);
        check(absent.getBalance() == 0, "Штраф удержан один раз из оплаты смены");

        Warehouse night = new Warehouse("Ночной", new Address(1, 1), 22, 6);
        check(night.isOpen(23 * 3600) && night.isOpen(2 * 3600), "Ночная смена склада");
        check(!night.isOpen(12 * 3600) && !night.isOpen(6 * 3600), "Время закрытия склада");
        check(night.getClosingTime(23 * 3600) == 30 * 3600, "Закрытие после полуночи");
        System.out.println("Все проверки пройдены");
    }
}
