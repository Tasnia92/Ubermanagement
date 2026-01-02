package com.uber.ubermanagement.controller;

import com.uber.ubermanagement.App;
import com.uber.ubermanagement.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RegisterController {
    
    @FXML private Label messageLabel;
    @FXML private ComboBox<String> userTypeCombo;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private VBox driverFieldsContainer;
    @FXML private TextField licenseField;
    @FXML private TextField vehicleNoField;
    @FXML private TextField vehicleTypeField;
    
    @FXML
    public void initialize() {
        messageLabel.setText("");
        // Populate user type combo box
        userTypeCombo.getItems().addAll("User", "Driver");
        
        // Handle User Type Change
        userTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Driver".equals(newVal)) {
                driverFieldsContainer.setVisible(true);
                driverFieldsContainer.setManaged(true);
            } else {
                driverFieldsContainer.setVisible(false);
                driverFieldsContainer.setManaged(false);
            }
        });
        
        // Initialize hidden state
        driverFieldsContainer.setVisible(false);
        driverFieldsContainer.setManaged(false);
    }
    
    @FXML
    private void handleRegister() {
        String userType = userTypeCombo.getValue();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        
        if (userType == null || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill all required fields");
            messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        
        // Driver specific validation
        if ("Driver".equalsIgnoreCase(userType)) {
            if (licenseField.getText().trim().isEmpty() || 
                vehicleNoField.getText().trim().isEmpty() || 
                vehicleTypeField.getText().trim().isEmpty()) {
                messageLabel.setText("Please fill all driver details");
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                return;
            }
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Check if email already exists
            String checkQuery = "SELECT id FROM users WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                messageLabel.setText("Email already registered");
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                return;
            }
            
            // Insert new user
            String insertQuery = "INSERT INTO users (name, email, password, user_type, phone) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.setString(2, email);
            insertStmt.setString(3, password);
            insertStmt.setString(4, userType.toLowerCase());
            insertStmt.setString(5, phone);
            
            int affected = insertStmt.executeUpdate();
            
            if (affected > 0) {
                // If driver, create driver entry
                if (userType.equalsIgnoreCase("driver")) {
                    ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        String driverQuery = "INSERT INTO drivers (user_id, name, email, license_number, vehicle_number, vehicle_type) VALUES (?, ?, ?, ?, ?, ?)";
                        PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
                        driverStmt.setInt(1, userId);
                        driverStmt.setString(2, name);
                        driverStmt.setString(3, email);
                        driverStmt.setString(4, licenseField.getText().trim());
                        driverStmt.setString(5, vehicleNoField.getText().trim());
                        driverStmt.setString(6, vehicleTypeField.getText().trim());
                        driverStmt.executeUpdate();
                    }
                }
                
                messageLabel.setText("Registration successful!");
                messageLabel.setStyle("-fx-text-fill: #51cf66;");
                
                // Clear fields
                nameField.clear();
                emailField.clear();
                phoneField.clear();
                passwordField.clear();
                userTypeCombo.setValue(null);
                licenseField.clear();
                vehicleNoField.clear();
                vehicleTypeField.clear();
                
                // Redirect to login after 2 seconds
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        javafx.application.Platform.runLater(() -> {
                            try {
                                App.setRoot("login");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            }
            
        } catch (Exception e) {
            messageLabel.setText("Registration failed: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBackToLogin() {
        try {
            App.setRoot("login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

}
