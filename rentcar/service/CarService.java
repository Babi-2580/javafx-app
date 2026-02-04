package rentcar.service;

import rentcar.Database;
import rentcar.model.Car;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarService {
    
    // SIMPLE METHOD: Get all cars
    public List<Car> getAllCars() {
        List<Car> cars = new ArrayList<>();
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM cars")) {
            
            while (rs.next()) {
                Car car = new Car();
                car.setCarId(rs.getInt("car_id"));
                car.setLicensePlate(rs.getString("license_plate"));
                car.setBrand(rs.getString("brand"));
                car.setModel(rs.getString("model"));
                car.setYear(rs.getInt("year"));
                car.setColor(rs.getString("color"));
                car.setDailyRate(rs.getDouble("daily_rate"));
                car.setStatus(rs.getString("status"));
                cars.add(car);
            }
        } catch (SQLException e) {
            System.out.println("Error getting cars: " + e.getMessage());
        }
        return cars;
    }
    
    // SIMPLE METHOD: Add car (NO IMAGE)
    public boolean addCar(String plate, String brand, String model, int year, String color, double rate) {
        String sql = "INSERT INTO cars (license_plate, brand, model, year, color, daily_rate) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, plate);
            stmt.setString(2, brand);
            stmt.setString(3, model);
            stmt.setInt(4, year);
            stmt.setString(5, color);
            stmt.setDouble(6, rate);
            
            int rows = stmt.executeUpdate();
            System.out.println("Car added: " + plate + " - Rows affected: " + rows);
            return rows > 0;
            
        } catch (SQLException e) {
            System.out.println("Error adding car: " + e.getMessage());
            return false;
        }
    }
    
    // ALTERNATIVE: Add car with Car object
    public boolean addCar(Car car) {
        return addCar(
            car.getLicensePlate(),
            car.getBrand(),
            car.getModel(),
            car.getYear(),
            car.getColor(),
            car.getDailyRate()
        );
    }
    
    // SIMPLE METHOD: Delete car
    public boolean deleteCar(int carId) {
        String sql = "DELETE FROM cars WHERE car_id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, carId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting car: " + e.getMessage());
            return false;
        }
    }
    
    // SIMPLE METHOD: Update car status
    public boolean updateCarStatus(int carId, String status) {
        String sql = "UPDATE cars SET status = ? WHERE car_id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, carId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
            return false;
        }
    }
    
    // SIMPLE METHOD: Add sample cars (NO IMAGES)
    public void addSampleCars() {
        System.out.println("Adding sample cars...");
        
        String[][] sampleCars = {
            {"CAR001", "Toyota", "Camry", "2023", "White", "55.00"},
            {"CAR002", "Honda", "Civic", "2023", "Black", "45.00"},
            {"CAR003", "BMW", "X5", "2023", "Blue", "120.00"},
            {"CAR004", "Mercedes", "E-Class", "2023", "Silver", "130.00"},
            {"CAR005", "Audi", "A4", "2023", "Red", "85.00"}
        };
        
        for (String[] data : sampleCars) {
            addCar(
                data[0],           // plate
                data[1],           // brand
                data[2],           // model
                Integer.parseInt(data[3]), // year
                data[4],           // color
                Double.parseDouble(data[5]) // rate
            );
        }
        
        System.out.println("Sample cars added!");
    }
}