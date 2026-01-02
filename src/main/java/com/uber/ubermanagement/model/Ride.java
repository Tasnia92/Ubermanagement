package com.uber.ubermanagement.model;

import javafx.beans.property.*;

public class Ride {
    private final IntegerProperty id;
    private final IntegerProperty userId;
    private final IntegerProperty driverId;
    private final StringProperty userName;
    private final StringProperty driverName;
    private final StringProperty pickupLocation;
    private final StringProperty dropoffLocation;
    private final StringProperty pickupTime;
    private final StringProperty status;
    private final DoubleProperty fare;
    
    public Ride() {
        this(0, 0, 0, "", "", "", "", "", "", 0.0);
    }
    
    public Ride(int id, int userId, int driverId, String userName, String driverName,
                String pickupLocation, String dropoffLocation, String pickupTime, 
                String status, double fare) {
        this.id = new SimpleIntegerProperty(id);
        this.userId = new SimpleIntegerProperty(userId);
        this.driverId = new SimpleIntegerProperty(driverId);
        this.userName = new SimpleStringProperty(userName);
        this.driverName = new SimpleStringProperty(driverName);
        this.pickupLocation = new SimpleStringProperty(pickupLocation);
        this.dropoffLocation = new SimpleStringProperty(dropoffLocation);
        this.pickupTime = new SimpleStringProperty(pickupTime);
        this.status = new SimpleStringProperty(status);
        this.fare = new SimpleDoubleProperty(fare);
    }
    
    // ID Property
    public IntegerProperty idProperty() { return id; }
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    
    // User ID Property
    public IntegerProperty userIdProperty() { return userId; }
    public int getUserId() { return userId.get(); }
    public void setUserId(int userId) { this.userId.set(userId); }
    
    // Driver ID Property
    public IntegerProperty driverIdProperty() { return driverId; }
    public int getDriverId() { return driverId.get(); }
    public void setDriverId(int driverId) { this.driverId.set(driverId); }
    
    // User Name Property
    public StringProperty userNameProperty() { return userName; }
    public String getUserName() { return userName.get(); }
    public void setUserName(String userName) { this.userName.set(userName); }
    
    // Driver Name Property
    public StringProperty driverNameProperty() { return driverName; }
    public String getDriverName() { return driverName.get(); }
    public void setDriverName(String driverName) { this.driverName.set(driverName); }
    
    // Pickup Location Property
    public StringProperty pickupLocationProperty() { return pickupLocation; }
    public String getPickupLocation() { return pickupLocation.get(); }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation.set(pickupLocation); }
    
    // Dropoff Location Property
    public StringProperty dropoffLocationProperty() { return dropoffLocation; }
    public String getDropoffLocation() { return dropoffLocation.get(); }
    public void setDropoffLocation(String dropoffLocation) { this.dropoffLocation.set(dropoffLocation); }
    
    // Pickup Time Property
    public StringProperty pickupTimeProperty() { return pickupTime; }
    public String getPickupTime() { return pickupTime.get(); }
    public void setPickupTime(String pickupTime) { this.pickupTime.set(pickupTime); }
    
    // Status Property
    public StringProperty statusProperty() { return status; }
    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    
    // Fare Property
    public DoubleProperty fareProperty() { return fare; }
    public double getFare() { return fare.get(); }
    public void setFare(double fare) { this.fare.set(fare); }
}
