import java.util.Map;
import java.util.function.Predicate;

public final class Customer {
    private final String name;
    private final Address address;

    public Customer(String name, Address address) {
        if (name == null || name.trim().isEmpty() || address == null) {
            throw new IllegalArgumentException("Некорректные данные пользователя");
        }

        this.name = name;
        this.address = address;
    }

    public Order createOrder(DeliveryService service, Map<Product, Integer> products,
                             Predicate<Map<Product, Integer>> acceptMissing) {
        if (service == null) {
            throw new IllegalArgumentException("Служба доставки не задана");
        }

        return service.placeOrder(this, products, acceptMissing);
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }
}
