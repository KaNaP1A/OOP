public final class AutomaticTransmission extends Transmission {
    private double oilTemperatureC;
    private boolean sportMode;
    private int maxEngineRpm;

    public AutomaticTransmission(String model, int gearCount, int maxEngineRpm) {
        super(model, gearCount);
        setMaxEngineRpm(maxEngineRpm);
        setOilTemperatureC(20);
    }

    public void shiftUp() {
        if (getCurrentGear() == 0 || getCurrentGear() == getGearCount()) {
            throw new IllegalStateException("Повысить передачу нельзя");
        }

        setCurrentGear(getCurrentGear() + 1);
    }

    public void shiftDown() {
        if (getCurrentGear() <= 1) {
            throw new IllegalStateException("Понизить передачу нельзя");
        }

        setCurrentGear(getCurrentGear() - 1);
    }

    public void warmUp(double degrees) {
        if (degrees <= 0 || Double.isNaN(degrees) || Double.isInfinite(degrees)) {
            throw new IllegalArgumentException("Нагрев должен быть положительным");
        }

        setOilTemperatureC(oilTemperatureC + degrees);
    }

    @Override
    public PowertrainType getType() { 
        return PowertrainType.GASOLINE; 
    }

    public double getOilTemperatureC() { 
        return oilTemperatureC;
    }

    public void setOilTemperatureC(double temperature) {
        if (temperature < -40 || temperature > 150 || Double.isNaN(temperature)) {
            throw new IllegalArgumentException("Температура вне рабочего диапазона");
        }

        oilTemperatureC = temperature;
    }

    public boolean isSportMode() { 
        return sportMode; 
    }

    public void setSportMode(boolean sportMode) { 
        this.sportMode = sportMode; 
    }

    public int getMaxEngineRpm() {
        return maxEngineRpm; 
    }

    public void setMaxEngineRpm(int rpm) {
        if (rpm <= 0) {
            throw new IllegalArgumentException("Максимальные обороты должны быть положительными");
        }
        
        maxEngineRpm = rpm;
    }
}
