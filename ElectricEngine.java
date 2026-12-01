public final class ElectricEngine extends Engine {
    private double batteryCapacityKwh;
    private double chargeKwh;
    private double consumptionKwhPer100Km;

    public ElectricEngine(String model, int powerHp, double batteryCapacityKwh, double consumptionKwhPer100Km) {
        super(model, powerHp);
        setBatteryCapacityKwh(batteryCapacityKwh);
        setConsumptionKwhPer100Km(consumptionKwhPer100Km);
        setChargeKwh(batteryCapacityKwh);
    }

    public void recharge(double kilowattHours) {
        if (kilowattHours <= 0 || Double.isNaN(kilowattHours)
             || Double.isInfinite(kilowattHours) 
             || chargeKwh + kilowattHours > batteryCapacityKwh) {
            throw new IllegalArgumentException("Недопустимый объём зарядки");
        }

        chargeKwh += kilowattHours;
    }

    public double estimateRangeKm() {
        return chargeKwh * 100 / consumptionKwhPer100Km;
    }

    @Override
    public PowertrainType getType() { 
        return PowertrainType.ELECTRIC; 
    }

    @Override
    public void consumeForDistance(double kilometers) {
        if (!isRunning() || kilometers <= 0 || Double.isNaN(kilometers) || Double.isInfinite(kilometers)) {
            throw new IllegalArgumentException("Двигатель должен работать, а расстояние — быть положительным");
        }

        double needed = kilometers * consumptionKwhPer100Km / 100;
        if (needed > chargeKwh) {
            throw new IllegalStateException("Недостаточно заряда");
        }

        chargeKwh -= needed;
    }

    public double getBatteryCapacityKwh() { 
        return batteryCapacityKwh; 
    }

    public void setBatteryCapacityKwh(double capacity) {
        if (capacity <= 0 || Double.isNaN(capacity) || Double.isInfinite(capacity) || capacity < chargeKwh) {
            throw new IllegalArgumentException("Недопустимая ёмкость батареи");
        }

        batteryCapacityKwh = capacity;
    }

    public double getChargeKwh() { 
        return chargeKwh; 
    }

    public void setChargeKwh(double charge) {
        if (charge < 0 || charge > batteryCapacityKwh || Double.isNaN(charge)) {
            throw new IllegalArgumentException("Заряд вне диапазона");
        }
        chargeKwh = charge;
    }

    public double getConsumptionKwhPer100Km() { 
        return consumptionKwhPer100Km; 
    }

    public void setConsumptionKwhPer100Km(double consumption) {
        if (consumption <= 0 || Double.isNaN(consumption) || Double.isInfinite(consumption)) {
            throw new IllegalArgumentException("Расход должен быть положительным");
        }
        
        consumptionKwhPer100Km = consumption;
    }
}
