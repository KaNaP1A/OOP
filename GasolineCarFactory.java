public final class GasolineCarFactory extends CarFactory {
    private String series;
    private int enginePowerHp;
    private int transmissionGears;

    public GasolineCarFactory(String brand, String country, int warrantyYears,
                              String series, int enginePowerHp, int transmissionGears) {
        super(brand, country, warrantyYears);
        setSeries(series);
        setEnginePowerHp(enginePowerHp);
        setTransmissionGears(transmissionGears);
    }

    @Override
    public Engine createEngine() {
        return new GasolineEngine(series + " Petrol", enginePowerHp, 55, 7.5);
    }

    @Override
    public Transmission createTransmission() {
        return new AutomaticTransmission(series + " Automatic", transmissionGears, 6500);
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

    public int getEnginePowerHp() { 
        return enginePowerHp; 
    }

    public void setEnginePowerHp(int power) {
        if (power <= 0) {
            throw new IllegalArgumentException("Мощность должна быть положительной");
        }
        
        enginePowerHp = power;
    }
    
    public int getTransmissionGears() { 
        return transmissionGears; 
    }

    public void setTransmissionGears(int gears) {
        if (gears < 1) {
            throw new IllegalArgumentException("Передач должно быть не меньше одной");
        }
        
        transmissionGears = gears;
    }
}
