import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Warehouse {
    private final String name;
    private final Address address;
    private final int opensAt;
    private final int closesAt;
    private final Map<Product, Integer> stock;
    private final List<Worker> workers;

    public Warehouse(String name, Address address, int opensAt, int closesAt) {
        if (name == null || name.trim().isEmpty() || address == null
                || opensAt < 0 || opensAt >= 24 || closesAt < 0 || closesAt >= 24) {
            throw new IllegalArgumentException("Некорректные данные склада");
        }

        this.name = name;
        this.address = address;
        this.opensAt = opensAt;
        this.closesAt = closesAt;
        this.stock = new HashMap<Product, Integer>();
        this.workers = new ArrayList<Worker>();
    }

    public static void validateProducts(Map<Product, Integer> products) {
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Список товаров пуст");
        }
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Некорректный список товаров");
            }
        }
    }

    public void orderFrom(Supplier supplier, Map<Product, Integer> products) {
        if (supplier == null) {
            throw new IllegalArgumentException("Поставщик не задан");
        }

        Map<Product, Integer> supplied = supplier.supply(products);
        for (Map.Entry<Product, Integer> entry : supplied.entrySet()) {
            stock.merge(entry.getKey(), entry.getValue(), Math::addExact);
        }
    }

    public boolean isOpen(long time) {
        int hour = (int) (time % 86400 / 3600);
        if (opensAt == closesAt) return true;
        if (opensAt < closesAt) return hour >= opensAt && hour < closesAt;
        return hour >= opensAt || hour < closesAt;
    }

    public long getClosingTime(long time) {
        if (!isOpen(time)) return time;
        if (opensAt == closesAt) return Long.MAX_VALUE;
        long day = time / 86400 * 86400;
        long closing = day + closesAt * 3600L;
        return closing > time ? closing : closing + 86400;
    }

    public Map<Product, Integer> availableProducts(Map<Product, Integer> requested) {
        Map<Product, Integer> available = new HashMap<Product, Integer>();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            int quantity = Math.min(entry.getValue(), stock.getOrDefault(entry.getKey(), 0));
            if (quantity > 0) available.put(entry.getKey(), quantity);
        }
        return available;
    }

    public void takeProducts(Map<Product, Integer> products) {
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            if (entry.getValue() <= 0 || getStock(entry.getKey()) < entry.getValue()) {
                throw new IllegalStateException("Недостаточно товара на складе");
            }
        }
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            stock.put(entry.getKey(), stock.get(entry.getKey()) - entry.getValue());
        }
    }

    public void addWorker(Worker worker) {
        if (!workers.contains(worker)) workers.add(worker);
    }

    public List<Worker> getWorkers() {
        return new ArrayList<Worker>(workers);
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }
}
