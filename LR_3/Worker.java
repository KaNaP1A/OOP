public abstract class Worker {
    private final String name;
    private Warehouse warehouse;
    private long shiftStart;
    private long shiftEnd;
    private long availableAt;
    private double balance;
    private boolean paid = true;

    protected Worker(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя работника не задано");
        }

        this.name = name;
    }

    public void startShift(Warehouse warehouse, long time, int hours) {
        if (warehouse == null || time < 0 || hours <= 0 || hours > 24) {
            throw new IllegalArgumentException("Некорректная смена");
        }
        if (!paid) {
            throw new IllegalStateException("Предыдущая смена еще не завершена");
        }

        this.warehouse = warehouse;
        this.shiftStart = time;
        this.shiftEnd = Math.addExact(time, hours * 3600L);
        this.availableAt = time;
        this.paid = false;
        warehouse.addWorker(this);
    }

    public void finishShift(long time) {
        if (!paid && time >= shiftEnd) {
            balance += (shiftEnd - shiftStart) * 300.0 / 3600;
            paid = true;
        }
    }

    protected void chargeFine(double amount) {
        balance -= amount;
    }

    public boolean canWorkAt(Warehouse warehouse, long start, long end) {
        return !paid && this.warehouse == warehouse && start >= shiftStart
                && start >= availableAt && end <= shiftEnd;
    }

    public void reserveUntil(long time) {
        availableAt = time;
    }

    public String getName() {
        return name;
    }

    public long getAvailableAt() {
        return availableAt;
    }

    public long getShiftEnd() {
        return shiftEnd;
    }

    public double getBalance() {
        return balance;
    }
}
