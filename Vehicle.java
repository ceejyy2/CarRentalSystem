public abstract class Vehicle {
    // Encapsulation: private fields, accessed only through getters
    private String plateNo;
    private String brand;
    private String model;
    private int seats;
    private String transmission;
    private double ratePerDay;

    // Constructor
    public Vehicle(String plateNo, String brand, String model, int seats,
                   String transmission, double ratePerDay) {
        this.plateNo = plateNo;
        this.brand = brand;
        this.model = model;
        this.seats = seats;
        this.transmission = transmission;
        this.ratePerDay = ratePerDay;
    }

    // Abstraction: every subclass MUST define its own car type
    public abstract String getCarType();

    public String getPlateNo() { return plateNo; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getSeats() { return seats; }
    public String getTransmission() { return transmission; }
    public double getRatePerDay() { return ratePerDay; }

    // One row for the car table
    public Object[] toRow() {
        return new Object[]{plateNo, brand, model, getCarType(), seats,
                transmission, String.format("%,.2f", ratePerDay)};
    }

    @Override
    public String toString() {
        return plateNo + " - " + brand + " " + model;
    }

    // Creates the correct subclass depending on the selected car type
    public static Vehicle create(String type, String plateNo, String brand, String model,
                                 int seats, String transmission, double rate) {
        switch (type) {
            case "Sedan":
                return new Sedan(plateNo, brand, model, seats, transmission, rate);
            case "SUV":
                return new SUV(plateNo, brand, model, seats, transmission, rate);
            case "PickUp":
                return new PickUp(plateNo, brand, model, seats, transmission, rate);
            default:
                return new SportsCar(plateNo, brand, model, seats, transmission, rate);
        }
    }
}

// Inheritance: each class extends Vehicle
// Polymorphism: each one overrides getCarType()
class Sedan extends Vehicle {
    public Sedan(String p, String b, String m, int s, String t, double r) {
        super(p, b, m, s, t, r);
    }
    @Override
    public String getCarType() { return "Sedan"; }
}

class SUV extends Vehicle {
    public SUV(String p, String b, String m, int s, String t, double r) {
        super(p, b, m, s, t, r);
    }
    @Override
    public String getCarType() { return "SUV"; }
}

class PickUp extends Vehicle {
    public PickUp(String p, String b, String m, int s, String t, double r) {
        super(p, b, m, s, t, r);
    }
    @Override
    public String getCarType() { return "PickUp"; }
}

class SportsCar extends Vehicle {
    public SportsCar(String p, String b, String m, int s, String t, double r) {
        super(p, b, m, s, t, r);
    }
    @Override
    public String getCarType() { return "Sports Car"; }
}