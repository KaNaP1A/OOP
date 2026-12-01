public abstract class Transmission {
    private String model;
    private int gearCount;
    private int currentGear;

    protected Transmission(String model, int gearCount) {
        setModel(model);
        setGearCount(gearCount);
    }

    public void engageDrive() {
        currentGear = 1;
    }

    public void park() {
        currentGear = 0;
    }

    public String getInfo() {
        return model + ", передач: " + gearCount;
    }

    public String getModel() { 
        return model; 
    }

    public final void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Модель коробки не задана");
        }

        this.model = model;
    }

    public int getGearCount() { 
        return gearCount; 
    }

    public final void setGearCount(int gearCount) {
        if (gearCount < 1 || gearCount < currentGear) {
            throw new IllegalArgumentException("Недопустимое число передач");
        }

        this.gearCount = gearCount;
    }

    public int getCurrentGear() { 
        return currentGear; 
    }

    public void setCurrentGear(int gear) {
        if (gear < 0 || gear > gearCount) {
            throw new IllegalArgumentException("Передача вне диапазона");
        }

        currentGear = gear;
    }
    
    public abstract PowertrainType getType();
}
