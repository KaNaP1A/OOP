public final class ElectricTransmission extends Transmission {
    private double reductionRatio;
    private int regenLevel;
    private int maxRegenLevel;

    public ElectricTransmission(String model, double reductionRatio, int maxRegenLevel) {
        super(model, 1);
        setReductionRatio(reductionRatio);
        setMaxRegenLevel(maxRegenLevel);
    }

    public void increaseRegeneration() {
        if (regenLevel == maxRegenLevel) {
            throw new IllegalStateException("Достигнут максимальный уровень рекуперации");
        }

        regenLevel++;
    }

    public void decreaseRegeneration() {
        if (regenLevel == 0) {
            throw new IllegalStateException("Рекуперация уже отключена");
        }

        regenLevel--;
    }

    public double calculateWheelRpm(double motorRpm) {
        if (motorRpm < 0 || Double.isNaN(motorRpm) || Double.isInfinite(motorRpm)) {
            throw new IllegalArgumentException("Недопустимые обороты двигателя");
        }
        
        return motorRpm / reductionRatio;
    }

    @Override
    public PowertrainType getType() { 
        return PowertrainType.ELECTRIC; 
    }

    public double getReductionRatio() { 
        return reductionRatio; 
    }

    public void setReductionRatio(double ratio) {
        if (ratio <= 0 || Double.isNaN(ratio) || Double.isInfinite(ratio)) {
            throw new IllegalArgumentException("Передаточное число должно быть положительным");
        }

        reductionRatio = ratio;
    }

    public int getRegenLevel() { 
        return regenLevel; 
    }

    public void setRegenLevel(int level) {
        if (level < 0 || level > maxRegenLevel) {
            throw new IllegalArgumentException("Уровень рекуперации вне диапазона");
        }

        regenLevel = level;
    }

    public int getMaxRegenLevel() { 
        return maxRegenLevel;
    }

    public void setMaxRegenLevel(int maxLevel) {
        if (maxLevel < 1 || maxLevel < regenLevel) {
            throw new IllegalArgumentException("Недопустимый максимум рекуперации");
        }
        
        maxRegenLevel = maxLevel;
    }
}
