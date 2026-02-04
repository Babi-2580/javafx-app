package rentcar.model;

import javafx.beans.property.*;

public class Customer {
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty licenseNumber = new SimpleStringProperty();
    
    public Customer() {}
    
    public Customer(String firstName, String lastName, String email, String phone, String licenseNumber) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setLicenseNumber(licenseNumber);
    }
    
    // Getters and Setters
    public int getCustomerId() { return customerId.get(); }
    public void setCustomerId(int customerId) { this.customerId.set(customerId); }
    public IntegerProperty customerIdProperty() { return customerId; }
    
    public String getFirstName() { return firstName.get(); }
    public void setFirstName(String firstName) { this.firstName.set(firstName); }
    public StringProperty firstNameProperty() { return firstName; }
    
    public String getLastName() { return lastName.get(); }
    public void setLastName(String lastName) { this.lastName.set(lastName); }
    public StringProperty lastNameProperty() { return lastName; }
    
    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    public StringProperty emailProperty() { return email; }
    
    public String getPhone() { return phone.get(); }
    public void setPhone(String phone) { this.phone.set(phone); }
    public StringProperty phoneProperty() { return phone; }
    
    public String getLicenseNumber() { return licenseNumber.get(); }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber.set(licenseNumber); }
    public StringProperty licenseNumberProperty() { return licenseNumber; }
    
    public String getFullName() {
        return getFirstName() + " " + getLastName();
    }
    
    @Override
    public String toString() {
        return getFullName() + " (" + getLicenseNumber() + ")";
    }
}