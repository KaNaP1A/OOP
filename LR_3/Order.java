import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class Order {
    private final Customer customer;
    private final Warehouse warehouse;
    private final Map<Product, Integer> products;
    private final Picker picker;
    private final Courier courier;
    private final long packingStart;
    private final long pickupTime;
    private final long deliveryTime;
    private final long returnTime;
    private final boolean noShow;
    private boolean fineApplied;

    public Order(Customer customer, Warehouse warehouse, Map<Product, Integer> products,
                 Picker picker, Courier courier, long packingStart, long pickupTime,
                 long deliveryTime, long returnTime, boolean noShow) {
        this.customer = customer;
        this.warehouse = warehouse;
        this.products = new HashMap<Product, Integer>(products);
        this.picker = picker;
        this.courier = courier;
        this.packingStart = packingStart;
        this.pickupTime = pickupTime;
        this.deliveryTime = deliveryTime;
        this.returnTime = returnTime;
        this.noShow = noShow;
    }

    public void update(long time) {
        if (noShow && !fineApplied && time >= returnTime) {
            courier.fine();
            fineApplied = true;
        }
    }

    public String getStatus(long time) {
        if (time < packingStart) return "Ожидает сборки";
        if (time < pickupTime) return "Собирается";
        if (time < deliveryTime) return "Доставляется";
        return "Доставлен";
    }

    public Customer getCustomer() {
        return customer;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Map<Product, Integer> getProducts() {
        return Collections.unmodifiableMap(new HashMap<Product, Integer>(products));
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public long getPackingStart() {
        return packingStart;
    }

    public long getPickupTime() {
        return pickupTime;
    }

    public long getDeliveryTime() {
        return deliveryTime;
    }

    public long getReturnTime() {
        return returnTime;
    }

    public double getTotal() {
        double total = 0;
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }
}
