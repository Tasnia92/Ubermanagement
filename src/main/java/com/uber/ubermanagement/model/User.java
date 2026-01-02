package com.uber.ubermanagement.model;

import javafx.beans.property.*;

public class User {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty email;
    private final StringProperty password;
    private final StringProperty userType;
    private final StringProperty phone;
    private final StringProperty createdAt;
    
    public User() {
        this(0, "", "", "", "", "", "");
    }
    
    public User(int id, String name, String email, String password, String userType, String phone) {
        this(id, name, email, password, userType, phone, "");
    }
    
    // Constructor for admin users table (without password and phone)
    public User(int id, String name, String email, String userType, String createdAt) {
        this(id, name, email, "", userType, "", createdAt);
    }
    
    // Constructor for admin users table with phone
    public User(int id, String name, String email, String phone, String userType, String createdAt, boolean withPhone) {
        this(id, name, email, "", userType, phone, createdAt);
    }
    
    public User(int id, String name, String email, String password, String userType, String phone, String createdAt) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.email = new SimpleStringProperty(email);
        this.password = new SimpleStringProperty(password);
        this.userType = new SimpleStringProperty(userType);
        this.phone = new SimpleStringProperty(phone);
        this.createdAt = new SimpleStringProperty(createdAt);
    }
    
    // ID Property
    public IntegerProperty idProperty() { return id; }
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    
    // Name Property
    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    
    // Email Property
    public StringProperty emailProperty() { return email; }
    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    
    // Password Property
    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
    public void setPassword(String password) { this.password.set(password); }
    
    // UserType Property
    public StringProperty userTypeProperty() { return userType; }
    public String getUserType() { return userType.get(); }
    public void setUserType(String userType) { this.userType.set(userType); }
    
    // Phone Property
    public StringProperty phoneProperty() { return phone; }
    public String getPhone() { return phone.get(); }
    public void setPhone(String phone) { this.phone.set(phone); }
    
    // CreatedAt Property
    public StringProperty createdAtProperty() { return createdAt; }
    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
}
