import java.util.HashMap;
import java.util.Map;

public final class Supplier {
    private final String name;
    private final Map<Product, Integer> stock;

    public Supplier(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название поставщика не задано");
        }

        this.name = name;
        this.stock = new HashMap<Product, Integer>();
    }

    public void addStock(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            throw new IllegalArgumentException("Некорректное количество товара");
        }

        stock.merge(product, quantity, Math::addExact);
    }

    public Map<Product, Integer> supply(Map<Product, Integer> requested) {
        Warehouse.validateProducts(requested);
        Map<Product, Integer> supplied = new HashMap<Product, Integer>();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            int quantity = Math.min(entry.getValue(), stock.getOrDefault(entry.getKey(), 0));
            if (quantity > 0) {
                supplied.put(entry.getKey(), quantity);
                stock.put(entry.getKey(), stock.get(entry.getKey()) - quantity);
            }
        }

        return supplied;
    }

    public String getName() {
        return name;
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }
}
