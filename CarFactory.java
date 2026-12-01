public abstract class CarFactory {
    private String brand;
    private String country;
    private int warrantyYears;

    protected CarFactory(String brand, String country, int warrantyYears) {
        setBrand(brand);
        setCountry(country);
        setWarrantyYears(warrantyYears);
    }

    public abstract Engine createEngine();
    public abstract Transmission createTransmission();
    public abstract Car createCar();

    public String getBrand() { 
        return brand; 
    }

    public final void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Марка не задана");
        }

        this.brand = brand;
    }

    public String getCountry() { 
        return country; 
    }

    public final void setCountry(String country) {
        if (country == null || country.trim().isEmpty()) {
            throw new IllegalArgumentException("Страна не задана");
        }

        this.country = country;
    }

    public int getWarrantyYears() { 
        return warrantyYears; 
    }

    public final void setWarrantyYears(int warrantyYears) {
        if (warrantyYears < 0) {
            throw new IllegalArgumentException("Гарантия не может быть отрицательной");
        }
        
        this.warrantyYears = warrantyYears;
    }
}
