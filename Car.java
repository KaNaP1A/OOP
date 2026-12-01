public final class Car {
    private String model;
    private Engine engine;
    private Transmission transmission;
    private double mileageKm;

    public Car(String model, Engine engine, Transmission transmission) {
        setModel(model);
        setEngine(engine);
        setTransmission(transmission);
    }

    public void start() {
        engine.start();
        transmission.engageDrive();
    }

    public void drive(double kilometers) {
        if (transmission.getCurrentGear() == 0) {
            throw new IllegalStateException("Сначала включите передачу");
        }

        engine.consumeForDistance(kilometers);
        mileageKm += kilometers;
    }

    public void stop() {
        transmission.park();
        engine.stop();
    }

    public String getInfo() {
        return model + " | двигатель: " + engine.getInfo() + " | трансмиссия: " 
                    + transmission.getInfo() + " | пробег: " + mileageKm + " км";
    }

    public String getModel() { 
        return model; 
    }

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Модель автомобиля не задана");
        }

        this.model = model;
    }

    public Engine getEngine() { 
        return engine; 
    }

    public void setEngine(Engine engine) {
        if (engine == null || engine.isRunning() || this.engine != null && this.engine.isRunning()
                || transmission != null && engine.getType() != transmission.getType()) {
            throw new IllegalArgumentException("Несовместимый двигатель или замена при работающем двигателе");
        }

        this.engine = engine;
    }

    public Transmission getTransmission() { 
        return transmission;
    }

    public void setTransmission(Transmission transmission) {
        if (transmission == null || engine != null && engine.isRunning()
            || engine != null && transmission.getType() != engine.getType()
            || transmission.getCurrentGear() != 0) {
            throw new IllegalArgumentException("Несовместимая трансмиссия или замена во время движения");
        }
        
        this.transmission = transmission;
    }
    
    public double getMileageKm() { 
        return mileageKm; 
    }

    public void setMileageKm(double mileageKm) {
        if (mileageKm < 0 || Double.isNaN(mileageKm) || Double.isInfinite(mileageKm)) {
            throw new IllegalArgumentException("Пробег не может быть отрицательным");
        }

        this.mileageKm = mileageKm;
    }
}
