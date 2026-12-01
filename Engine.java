public abstract class Engine {
    private String model;
    private int powerHp;
    private boolean running;

    protected Engine(String model, int powerHp) {
        setModel(model);
        setPowerHp(powerHp);
    }

    public void start() {
        if (running) {
            throw new IllegalStateException("Двигатель уже запущен");
        }

        running = true;
    }

    public void stop() {
        if (!running) {
            throw new IllegalStateException("Двигатель уже остановлен");
        }

        running = false;
    }

    public String getInfo() {
        return model + ", " + powerHp + " л. с.";
    }

    public abstract void consumeForDistance(double kilometers);

    public String getModel() { 
        return model; 
    }
    
    public final void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Модель двигателя не задана");
        }

        this.model = model;
    }

    public int getPowerHp() { 
        return powerHp; 
    }

    public final void setPowerHp(int powerHp) {
        if (powerHp <= 0) {
            throw new IllegalArgumentException("Мощность должна быть положительной");
        }

        this.powerHp = powerHp;
    }

    public boolean isRunning() { 
        return running; 
    }

    public void setRunning(boolean running) { 
        this.running = running; 
    }
    
    public abstract PowertrainType getType();
}
