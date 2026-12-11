import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;

public final class DeliveryService {
    private final List<Warehouse> warehouses;
    private final List<Customer> customers;
    private final List<Order> orders;
    private final DoubleSupplier random;
    private final double noShowProbability;
    private long time;

    public DeliveryService(long time, double noShowProbability, DoubleSupplier random) {
        if (time < 0 || !Double.isFinite(noShowProbability) || noShowProbability < 0
                || noShowProbability > 1 || random == null) {
            throw new IllegalArgumentException("Некорректные настройки службы доставки");
        }

        this.time = time;
        this.noShowProbability = noShowProbability;
        this.random = random;
        this.warehouses = new ArrayList<Warehouse>();
        this.customers = new ArrayList<Customer>();
        this.orders = new ArrayList<Order>();
    }

    public void addWarehouse(Warehouse warehouse) {
        if (warehouse == null || warehouses.contains(warehouse)) {
            throw new IllegalArgumentException("Склад уже добавлен или не задан");
        }
        warehouses.add(warehouse);
    }

    public Customer registerCustomer(String name, Address address) {
        Customer customer = new Customer(name, address);
        customers.add(customer);
        return customer;
    }

    public Order placeOrder(Customer customer, Map<Product, Integer> requested,
                            Predicate<Map<Product, Integer>> acceptMissing) {
        if (!customers.contains(customer) || acceptMissing == null) {
            throw new IllegalArgumentException("Пользователь не зарегистрирован или решение не задано");
        }
        Warehouse.validateProducts(requested);
        Map<Product, Integer> request = new HashMap<Product, Integer>(requested);
        Plan best = null;
        for (Warehouse warehouse : warehouses) {
            if (!warehouse.isOpen(time)) continue;
            Map<Product, Integer> available = warehouse.availableProducts(request);
            if (available.isEmpty()) continue;
            Plan plan = findPlan(warehouse, customer, available);
            if (plan != null && (best == null || plan.deliveryTime < best.deliveryTime)) best = plan;
        }
        if (best == null) return null;

        Map<Product, Integer> missing = new HashMap<Product, Integer>();
        for (Map.Entry<Product, Integer> entry : request.entrySet()) {
            int quantity = entry.getValue() - best.products.getOrDefault(entry.getKey(), 0);
            if (quantity > 0) missing.put(entry.getKey(), quantity);
        }
        if (!missing.isEmpty() && !acceptMissing.test(Collections.unmodifiableMap(missing))) return null;

        double chance = random.getAsDouble();
        if (!Double.isFinite(chance) || chance < 0 || chance >= 1) {
            throw new IllegalStateException("Некорректное случайное число");
        }
        boolean noShow = chance < noShowProbability;
        best.warehouse.takeProducts(best.products);
        best.picker.reserveUntil(best.pickupReady);
        best.courier.reserveUntil(noShow ? best.courier.getShiftEnd() : best.returnTime);
        Order order = new Order(customer, best.warehouse, best.products, best.picker, best.courier,
                best.packingStart, best.pickupTime, best.deliveryTime, best.returnTime, noShow);
        orders.add(order);
        return order;
    }

    private Plan findPlan(Warehouse warehouse, Customer customer, Map<Product, Integer> products) {
        Plan best = null;
        long closingTime = warehouse.getClosingTime(time);
        for (Worker worker : warehouse.getWorkers()) {
            if (!(worker instanceof Picker)) continue;
            Picker picker = (Picker) worker;
            long packingStart = Math.max(time, picker.getAvailableAt());
            long ready = packingStart + picker.getPackingTime(products.size());
            if (ready >= closingTime || !picker.canWorkAt(warehouse, packingStart, ready)) continue;
            for (Worker other : warehouse.getWorkers()) {
                if (!(other instanceof Courier)) continue;
                Courier courier = (Courier) other;
                long pickup = Math.max(ready, courier.getAvailableAt());
                long travel = courier.getTravelTime(warehouse.getAddress(), customer.getAddress());
                long delivery = pickup + 60 + travel + 60;
                long returned = delivery + travel;
                if (pickup >= closingTime || !courier.canWorkAt(warehouse, pickup, returned)) continue;
                if (best == null || delivery < best.deliveryTime) {
                    best = new Plan(warehouse, products, picker, courier, packingStart, ready,
                                    pickup, delivery, returned);
                }
            }
        }
        return best;
    }

    public void advanceTime(long seconds) {
        if (seconds < 0) throw new IllegalArgumentException("Время не может идти назад");
        time = Math.addExact(time, seconds);
        for (Order order : orders) order.update(time);
        for (Warehouse warehouse : warehouses) {
            for (Worker worker : warehouse.getWorkers()) worker.finishShift(time);
        }
    }

    public long getTime() {
        return time;
    }

    public List<Order> getOrders() {
        return new ArrayList<Order>(orders);
    }

    private static final class Plan {
        private final Warehouse warehouse;
        private final Map<Product, Integer> products;
        private final Picker picker;
        private final Courier courier;
        private final long packingStart;
        private final long pickupReady;
        private final long pickupTime;
        private final long deliveryTime;
        private final long returnTime;

        private Plan(Warehouse warehouse, Map<Product, Integer> products, Picker picker, Courier courier,
                     long packingStart, long pickupReady, long pickupTime, long deliveryTime, long returnTime) {
            this.warehouse = warehouse;
            this.products = products;
            this.picker = picker;
            this.courier = courier;
            this.packingStart = packingStart;
            this.pickupReady = pickupReady;
            this.pickupTime = pickupTime;
            this.deliveryTime = deliveryTime;
            this.returnTime = returnTime;
        }
    }
}
