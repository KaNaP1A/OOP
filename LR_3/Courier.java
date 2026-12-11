public final class Courier extends Worker {
    public Courier(String name) {
        super(name);
    }

    public long getTravelTime(Address warehouse, Address customer) {
        return (long) Math.ceil(warehouse.distanceTo(customer) * 30);
    }

    public void fine() {
        chargeFine(300);
    }
}
