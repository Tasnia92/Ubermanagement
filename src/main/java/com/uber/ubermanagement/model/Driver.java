package com.uber.ubermanagement.model;

import javafx.beans.property.*;

public class Driver {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty email;
    private final StringProperty status;
    private final IntegerProperty totalRides;
    private final StringProperty licenseNumber;
    private final StringProperty vehicleNumber;
    private final StringProperty vehicleType;

    public Driver(int id, String name, String email, String status, int totalRides, 
                 String licenseNumber, String vehicleNumber, String vehicleType) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.email = new SimpleStringProperty(email);
        this.status = new SimpleStringProperty(status);
        this.totalRides = new SimpleIntegerProperty(totalRides);
        this.licenseNumber = new SimpleStringProperty(licenseNumber);
        this.vehicleNumber = new SimpleStringProperty(vehicleNumber);
        this.vehicleType = new SimpleStringProperty(vehicleType);
    }

    // ID
    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    // Name
    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    // Email
    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }
    public StringProperty emailProperty() { return email; }

    // Status
    public String getStatus() { return status.get(); }
    public void setStatus(String value) { status.set(value); }
    public StringProperty statusProperty() { return status; }

    // Total Rides
    public int getTotalRides() { return totalRides.get(); }
    public void setTotalRides(int value) { totalRides.set(value); }
    public IntegerProperty totalRidesProperty() { return totalRides; }

    // License Number
    public String getLicenseNumber() { return licenseNumber.get(); }
    public void setLicenseNumber(String value) { licenseNumber.set(value); }
    public StringProperty licenseNumberProperty() { return licenseNumber; }

    // Vehicle Number
    public String getVehicleNumber() { return vehicleNumber.get(); }
    public void setVehicleNumber(String value) { vehicleNumber.set(value); }
    public StringProperty vehicleNumberProperty() { return vehicleNumber; }

    // Vehicle Type
    public String getVehicleType() { return vehicleType.get(); }
    public void setVehicleType(String value) { vehicleType.set(value); }
    public StringProperty vehicleTypeProperty() { return vehicleType; }
}
