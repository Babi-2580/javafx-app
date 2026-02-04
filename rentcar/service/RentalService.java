package rentcar.service;

import rentcar.Database;
import java.sql.*;

public class RentalService {
    
    public boolean rentCar(int carId, int customerId, int days) {
        String sql = "UPDATE cars SET status = 'rented' WHERE car_id = ?";
        String rentalSql = "INSERT INTO rentals (car_id, customer_id, rental_date, return_date, total_amount) VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY), ?)";
        
        try (Connection conn = Database.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            // Update car status
            PreparedStatement stmt1 = conn.prepareStatement(sql);
            stmt1.setInt(1, carId);
            stmt1.executeUpdate();
            
            // Create rental record
            PreparedStatement stmt2 = conn.prepareStatement(rentalSql);
            stmt2.setInt(1, carId);
            stmt2.setInt(2, customerId);
            stmt2.setInt(3, days);
            stmt2.setDouble(4, days * getDailyRate(carId));
            stmt2.executeUpdate();
            
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean returnCar(int carId, int rentalId) {
        String sql = "UPDATE cars SET status = 'available' WHERE car_id = ?";
        String rentalSql = "UPDATE rentals SET status = 'completed' WHERE rental_id = ?";
        
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            
            PreparedStatement stmt1 = conn.prepareStatement(sql);
            stmt1.setInt(1, carId);
            stmt1.executeUpdate();
            
            PreparedStatement stmt2 = conn.prepareStatement(rentalSql);
            stmt2.setInt(1, rentalId);
            stmt2.executeUpdate();
            
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private double getDailyRate(int carId) throws SQLException {
        String sql = "SELECT daily_rate FROM cars WHERE car_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, carId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getDouble("daily_rate") : 0;
        }
    }
}