public final class ElectricCarFactory extends CarFactory {
    private String series;
    private int motorPowerHp;
    private double batteryCapacityKwh;

    public ElectricCarFactory(String brand, String country, int warrantyYears, String series, 
                            int motorPowerHp, double batteryCapacityKwh) {
        super(brand, country, warrantyYears);
        setSeries(series);
        setMotorPowerHp(motorPowerHp);
        setBatteryCapacityKwh(batteryCapacityKwh);
    }

    @Override
    public Engine createEngine() {
        return new ElectricEngine(series + " Motor", motorPowerHp, batteryCapacityKwh, 18);
    }

    @Override
    public Transmission createTransmission() {
        return new ElectricTransmission(series + " Reducer", 9.0, 3);
    }

    @Override
    public Car createCar() {
        return new Car(getBrand() + " " + series, createEngine(), createTransmission());
    }

    public String getSeries() { 
        return series; 
    }

    public void setSeries(String series) {
        if (series == null || series.trim().isEmpty()) {
            throw new IllegalArgumentException("Серия не задана");
        }

        this.series = series;
    }

    public int getMotorPowerHp() { 
        return motorPowerHp; 
    }

    public void setMotorPowerHp(int power) {
        if (power <= 0) {
            throw new IllegalArgumentException("Мощность должна быть положительной");
        }

        motorPowerHp = power;
    }

    public double getBatteryCapacityKwh() { 
        return batteryCapacityKwh; 
    }

    public void setBatteryCapacityKwh(double capacity) {
        if (capacity <= 0 || Double.isNaN(capacity) || Double.isInfinite(capacity)) {
            throw new IllegalArgumentException("Ёмкость должна быть положительной");
        }
        
        batteryCapacityKwh = capacity;
    }
}
