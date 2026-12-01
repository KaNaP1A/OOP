import java.util.ArrayList;
import java.util.List;

public final class Showroom {
    private String name;
    private CarFactory factory;
    private List<Car> cars;

    public Showroom(String name, CarFactory factory) {
        setName(name);
        setFactory(factory);
        setCars(new ArrayList<Car>());
    }

    public Car addCar() {
        Car car = factory.createCar();
        cars.add(car);
        return car;
    }

    public void takeTestDrive(Car car, double kilometers) {
        if (!cars.contains(car)) {
            throw new IllegalArgumentException("Автомобиль не числится в салоне");
        }

        car.start();
        try {
            car.drive(kilometers);
        } finally {
            car.stop();
        }
    }

    public void printCars() {
        for (Car car : cars) {
            System.out.println(car.getInfo());
        }
    }

    public String getName() {
        return name; 
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название салона не задано");
        }

        this.name = name;
    }

    public CarFactory getFactory() { 
        return factory; 
    }

    public void setFactory(CarFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("Фабрика не задана");
        }

        this.factory = factory;
    }
    
    public List<Car> getCars() { 
        return new ArrayList<Car>(cars); 
    }

    public void setCars(List<Car> cars) {
        if (cars == null || cars.contains(null)) {
            throw new IllegalArgumentException("Список автомобилей некорректен");
        }

        this.cars = new ArrayList<Car>(cars);
    }

    public static void main(String[] args) {
        CarFactory electric = new ElectricCarFactory("Volta", "Россия", 5, "E1", 200, 72);
        CarFactory gasoline = new GasolineCarFactory("Volta", "Россия", 3, "G1", 150, 6);
        Showroom showroom = new Showroom("Автосалон", electric);

        Car electricCar = showroom.addCar();
        showroom.setFactory(gasoline);
        Car gasolineCar = showroom.addCar();
        showroom.takeTestDrive(electricCar, 50);
        showroom.takeTestDrive(gasolineCar, 80);
        showroom.printCars();
    }
}
