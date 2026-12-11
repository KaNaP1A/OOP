public final class Address {
    private final int x;
    private final int y;

    public Address(int x, int y) {
        if (x < 1 || x > 100 || y < 1 || y > 100) {
            throw new IllegalArgumentException("Координаты должны быть от 1 до 100");
        }

        this.x = x;
        this.y = y;
    }

    public double distanceTo(Address other) {
        if (other == null) {
            throw new IllegalArgumentException("Адрес не задан");
        }

        return Math.hypot(x - other.x, y - other.y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
