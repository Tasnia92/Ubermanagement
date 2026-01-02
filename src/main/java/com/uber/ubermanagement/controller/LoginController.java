package com.uber.ubermanagement.controller;

import com.uber.ubermanagement.App;
import com.uber.ubermanagement.util.DatabaseConnection;
import com.uber.ubermanagement.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {
    
    @FXML private ComboBox<String> userTypeCombo;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    
    @FXML
    public void initialize() {
        errorLabel.setText("");
        // Populate user type combo box
        userTypeCombo.getItems().addAll("Admin", "User", "Driver");
    }
    
    @FXML
    private void handleLogin() {
        String userType = userTypeCombo.getValue();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        if (userType == null || userType.isEmpty()) {
            errorLabel.setText("Please select user type");
            return;
        }
        
        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill all fields");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT * FROM users WHERE email = ? AND user_type = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, userType.toLowerCase());
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Check password
                String dbPassword = rs.getString("password");
                if (password.equals(dbPassword)) {
                    // Login successful
                    Session.setUser(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("user_type")
                    );
                    
                    // If driver, get driver ID
                    if (userType.equalsIgnoreCase("driver")) {
                        String driverQuery = "SELECT id FROM drivers WHERE user_id = ?";
                        PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
                        driverStmt.setInt(1, Session.getUserId());
                        ResultSet driverRs = driverStmt.executeQuery();
                        if (driverRs.next()) {
                            Session.setDriverId(driverRs.getInt("id"));
                        }
                    }
                    
                    // Navigate to appropriate dashboard
                    String dashboard = "";
                    switch (userType.toLowerCase()) {
                        case "admin":
                            dashboard = "admin_dashboard";
                            break;
                        case "user":
                            dashboard = "user_dashboard";
                            break;
                        case "driver":
                            dashboard = "driver_dashboard";
                            break;
                    }
                    
                    App.setRoot(dashboard);
                } else {
                    errorLabel.setText("Invalid password");
                }
            } else {
                errorLabel.setText("User not found");
            }
            
        } catch (Exception e) {
            errorLabel.setText("Login failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRegister() {
        try {
            App.setRoot("register");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
