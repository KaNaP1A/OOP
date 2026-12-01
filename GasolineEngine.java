public final class GasolineEngine extends Engine {
    private double tankCapacityLiters;
    private double fuelLiters;
    private double consumptionLitersPer100Km;

    public GasolineEngine(String model, int powerHp, double tankCapacityLiters, double consumptionLitersPer100Km) {
        super(model, powerHp);
        setTankCapacityLiters(tankCapacityLiters);
        setConsumptionLitersPer100Km(consumptionLitersPer100Km);
        setFuelLiters(tankCapacityLiters);
    }

    public void refuel(double liters) {
        if (liters <= 0 || Double.isNaN(liters) || Double.isInfinite(liters)
             || fuelLiters + liters > tankCapacityLiters) {
            throw new IllegalArgumentException("Недопустимый объём заправки");
        }

        fuelLiters += liters;
    }

    public double estimateRangeKm() {
        return fuelLiters * 100 / consumptionLitersPer100Km;
    }

    @Override
    public PowertrainType getType() { 
        return PowertrainType.GASOLINE; 
    }

    @Override
    public void consumeForDistance(double kilometers) {
        if (!isRunning() || kilometers <= 0 || Double.isNaN(kilometers) || Double.isInfinite(kilometers)) {
            throw new IllegalArgumentException("Двигатель должен работать, а расстояние — быть положительным");
        }

        double needed = kilometers * consumptionLitersPer100Km / 100;
        if (needed > fuelLiters) {
            throw new IllegalStateException("Недостаточно топлива");
        }

        fuelLiters -= needed;
    }

    public double getTankCapacityLiters() { 
        return tankCapacityLiters; 
    }

    public void setTankCapacityLiters(double capacity) {
        if (capacity <= 0 || Double.isNaN(capacity) || Double.isInfinite(capacity) || capacity < fuelLiters) {
            throw new IllegalArgumentException("Недопустимая ёмкость бака");
        }

        tankCapacityLiters = capacity;
    }
    
    public double getFuelLiters() { 
        return fuelLiters; 
    }

    public void setFuelLiters(double fuel) {
        if (fuel < 0 || fuel > tankCapacityLiters || Double.isNaN(fuel)) {
            throw new IllegalArgumentException("Топливо вне диапазона");
        }

        fuelLiters = fuel;
    }

    public double getConsumptionLitersPer100Km() { 
        return consumptionLitersPer100Km;
    }

    public void setConsumptionLitersPer100Km(double consumption) {
        if (consumption <= 0 || Double.isNaN(consumption) || Double.isInfinite(consumption)) {
            throw new IllegalArgumentException("Расход должен быть положительным");
        }
        
        consumptionLitersPer100Km = consumption;
    }
}
