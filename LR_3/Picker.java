public final class Picker extends Worker {
    public Picker(String name) {
        super(name);
    }

    public long getPackingTime(int productTypes) {
        return productTypes * 45L;
    }
}
