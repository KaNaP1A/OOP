public final class Product {
    private final int id;
    private final String name;
    private final double price;

    public Product(int id, String name, double price) {
        if (id <= 0 || name == null || name.trim().isEmpty() || !Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Некорректные данные товара");
        }

        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Product && id == ((Product) other).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
