package rentcar.model;

public class Car {
    private int carId;
    private String licensePlate;
    private String brand;
    private String model;
    private int year;
    private String color;
    private double dailyRate;
    private String status;
    
    // SIMPLE CONSTRUCTOR
    public Car() {}
    
    public Car(String licensePlate, String brand, String model, int year, String color, double dailyRate) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.color = color;
        this.dailyRate = dailyRate;
        this.status = "available";
    }
    
    // SIMPLE GETTERS & SETTERS (MUST match names exactly)
    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }
    
    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return brand + " " + model + " (" + licensePlate + ")";
    }
}