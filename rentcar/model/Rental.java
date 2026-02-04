package rentcar.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Rental {
    private final IntegerProperty rentalId = new SimpleIntegerProperty();
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final IntegerProperty carId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> rentalDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> returnDate = new SimpleObjectProperty<>();
    private final DoubleProperty totalAmount = new SimpleDoubleProperty();
    private final StringProperty status = new SimpleStringProperty();
    private final StringProperty customerName = new SimpleStringProperty();
    private final StringProperty carDetails = new SimpleStringProperty();
    
    public Rental() {}
    
    // Getters and Setters
    public int getRentalId() { return rentalId.get(); }
    public void setRentalId(int rentalId) { this.rentalId.set(rentalId); }
    public IntegerProperty rentalIdProperty() { return rentalId; }
    
    public int getCustomerId() { return customerId.get(); }
    public void setCustomerId(int customerId) { this.customerId.set(customerId); }
    public IntegerProperty customerIdProperty() { return customerId; }
    
    public int getCarId() { return carId.get(); }
    public void setCarId(int carId) { this.carId.set(carId); }
    public IntegerProperty carIdProperty() { return carId; }
    
    public LocalDate getRentalDate() { return rentalDate.get(); }
    public void setRentalDate(LocalDate rentalDate) { this.rentalDate.set(rentalDate); }
    public ObjectProperty<LocalDate> rentalDateProperty() { return rentalDate; }
    
    public LocalDate getReturnDate() { return returnDate.get(); }
    public void setReturnDate(LocalDate returnDate) { this.returnDate.set(returnDate); }
    public ObjectProperty<LocalDate> returnDateProperty() { return returnDate; }
    
    public double getTotalAmount() { return totalAmount.get(); }
    public void setTotalAmount(double totalAmount) { this.totalAmount.set(totalAmount); }
    public DoubleProperty totalAmountProperty() { return totalAmount; }
    
    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }
    
    public String getCustomerName() { return customerName.get(); }
    public void setCustomerName(String customerName) { this.customerName.set(customerName); }
    public StringProperty customerNameProperty() { return customerName; }
    
    public String getCarDetails() { return carDetails.get(); }
    public void setCarDetails(String carDetails) { this.carDetails.set(carDetails); }
    public StringProperty carDetailsProperty() { return carDetails; }
}