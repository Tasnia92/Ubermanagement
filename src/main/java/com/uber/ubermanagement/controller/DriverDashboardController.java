package com.uber.ubermanagement.controller;

import com.uber.ubermanagement.App;
import com.uber.ubermanagement.model.Ride;
import com.uber.ubermanagement.util.DatabaseConnection;
import com.uber.ubermanagement.util.Session;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class DriverDashboardController {
    
    @FXML private Label driverNameLabel;
    @FXML private Label driverEmailLabel;
    @FXML private ToggleButton statusToggle;
    @FXML private Label statusLabel;
    @FXML private Label timestampLabel;
    @FXML private Label totalRidesLabel;
    @FXML private Label todayRidesLabel;
    @FXML private Label notificationBadge;
    
    @FXML private TableView<Ride> ridesTable;
    @FXML private TableColumn<Ride, String> timeColumn;
    @FXML private TableColumn<Ride, String> pickupColumn;
    @FXML private TableColumn<Ride, String> dropoffColumn;
    @FXML private TableColumn<Ride, String> userColumn;
    @FXML private TableColumn<Ride, Double> fareAvailColumn;
    @FXML private TableColumn<Ride, Void> actionsColumn;
    
    // My Rides Table (Accepted Rides)
    @FXML private TableView<Ride> myRidesTable;
    @FXML private TableColumn<Ride, String> myTimeColumn;
    @FXML private TableColumn<Ride, String> myPickupColumn;
    @FXML private TableColumn<Ride, String> myDropoffColumn;
    @FXML private TableColumn<Ride, String> myUserColumn;
    @FXML private TableColumn<Ride, Double> myFareColumn;
    @FXML private TableColumn<Ride, Void> myActionsColumn;
    
    @FXML private Button dashboardBtn;
    @FXML private Button notificationsBtn;
    @FXML private Button historyBtn;
    @FXML private Button profileBtn;
    
    // Content Panels
    @FXML private VBox dashboardPanel;
    @FXML private VBox notificationsPanel;
    @FXML private VBox historyPanel;
    @FXML private VBox profilePanel;
    @FXML private VBox notificationsContainer;
    
    // History Panel Elements
    @FXML private ComboBox<String> historyFilterCombo;
    @FXML private TableView<Ride> historyTable;
    @FXML private TableColumn<Ride, String> historyTimeColumn;
    @FXML private TableColumn<Ride, String> historyPickupColumn;
    @FXML private TableColumn<Ride, String> historyDropoffColumn;
    @FXML private TableColumn<Ride, String> historyUserColumn;
    @FXML private TableColumn<Ride, Double> historyFareColumn;
    @FXML private TableColumn<Ride, String> historyStatusColumn;
    
    // Profile Panel Elements
    @FXML private TextField profileNameField;
    @FXML private TextField profileEmailField;
    @FXML private TextField profilePhoneField;
    @FXML private PasswordField profilePasswordField;
    @FXML private TextField profileLicenseField;
    @FXML private TextField profileVehicleNoField;
    @FXML private TextField profileVehicleTypeField;
    @FXML private TextField profileStatusField;
    @FXML private TextField profileMemberSinceField;
    @FXML private Label profileMessageLabel;
    @FXML private Button editProfileBtn;
    @FXML private Button saveProfileBtn;
    @FXML private Button cancelEditBtn;
    @FXML private Label totalCompletedText;
    @FXML private Label totalEarnedText;
    
    private ObservableList<Ride> ridesList = FXCollections.observableArrayList();
    private ObservableList<Ride> myRidesList = FXCollections.observableArrayList();
    private ObservableList<Ride> historyList = FXCollections.observableArrayList();
    private Timer timer;
    private boolean isOnline = false;
    private boolean isEditMode = false;
    
    @FXML
    public void initialize() {
        driverNameLabel.setText(Session.getUserName());
        driverEmailLabel.setText(Session.getUserEmail());
        
        // Setup table columns
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        pickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        dropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        fareAvailColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        
        // Add action buttons to table
        addActionButtons();
        ridesTable.setItems(ridesList);
        
        // Setup My Rides table
        myTimeColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        myPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        myDropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        myUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        myFareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        addMyRidesActionButtons();
        myRidesTable.setItems(myRidesList);
        
        // Setup history table
        historyTimeColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        historyPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        historyDropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        historyUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        historyFareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        historyStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        historyTable.setItems(historyList);
        
        // Setup history filter
        historyFilterCombo.getItems().addAll("All", "Pending", "Confirmed", "Completed", "Cancelled");
        historyFilterCombo.setValue("All");
        historyFilterCombo.setOnAction(e -> loadHistory());
        
        // Load data
        loadDriverStatus();
        loadStatistics();
        loadAvailableRides();
        loadMyRides();
        
        // Start timestamp update
        startTimestampUpdate();
    }
    
    private void addActionButtons() {
        Callback<TableColumn<Ride, Void>, TableCell<Ride, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button acceptBtn = new Button("Accept");
                
                {
                    acceptBtn.setStyle("-fx-background-color: #20c997; -fx-text-fill: white; " +
                                      "-fx-padding: 5 15; -fx-cursor: hand;");
                    acceptBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        acceptRide(ride);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        // Disable button if driver is offline
                        acceptBtn.setDisable(!isOnline);
                        if (!isOnline) {
                            acceptBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; " +
                                             "-fx-padding: 5 15; -fx-opacity: 0.6;");
                        } else {
                            acceptBtn.setStyle("-fx-background-color: #20c997; -fx-text-fill: white; " +
                                             "-fx-padding: 5 15; -fx-cursor: hand;");
                        }
                        HBox buttons = new HBox(acceptBtn);
                        buttons.setAlignment(Pos.CENTER);
                        setGraphic(buttons);
                    }
                }
            };
        };
        actionsColumn.setCellFactory(cellFactory);
    }
    
    private void acceptRide(Ride ride) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "UPDATE rides SET driver_id = ?, status = 'confirmed' WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getDriverId());
            stmt.setInt(2, ride.getId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                loadAvailableRides();
                loadMyRides();
                loadStatistics();
                showAlert("Success", "Ride accepted successfully!");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to accept ride: " + e.getMessage());
        }
    }
    
    private void addMyRidesActionButtons() {
        Callback<TableColumn<Ride, Void>, TableCell<Ride, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button cancelBtn = new Button("Cancel");
                
                {
                    cancelBtn.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white; " +
                                      "-fx-padding: 3 8; -fx-cursor: hand; -fx-font-size: 10px;");
                    cancelBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        cancelRide(ride);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(cancelBtn);
                    }
                }
            };
        };
        myActionsColumn.setCellFactory(cellFactory);
    }
    
    private void cancelRide(Ride ride) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "UPDATE rides SET status = 'cancelled', driver_id = NULL WHERE id = ? AND driver_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, ride.getId());
            stmt.setInt(2, Session.getDriverId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                loadMyRides();
                loadAvailableRides();
                loadStatistics();
                showAlert("Success", "Ride cancelled!");
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to cancel ride: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadMyRides() {
        myRidesList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT r.id, r.pickup_location, r.dropoff_location, r.pickup_time, r.fare, " +
                          "u.name as user_name FROM rides r " +
                          "JOIN users u ON r.user_id = u.id " +
                          "WHERE r.driver_id = ? AND r.status = 'confirmed' " +
                          "ORDER BY r.pickup_time ASC";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getDriverId());
            ResultSet rs = stmt.executeQuery();
            
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
            
            while (rs.next()) {
                String pickupTime = rs.getString("pickup_time");
                try {
                    java.util.Date date = inputFormat.parse(pickupTime);
                    pickupTime = outputFormat.format(date);
                } catch (Exception e) {
                    // Keep original if parsing fails
                }
                
                Ride ride = new Ride(
                    rs.getInt("id"),
                    0, 0,
                    rs.getString("user_name"),
                    "",
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    pickupTime,
                    "confirmed",
                    rs.getDouble("fare")
                );
                myRidesList.add(ride);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadDriverStatus() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT is_online FROM drivers WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getDriverId());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                isOnline = rs.getBoolean("is_online");
                updateStatusUI();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void toggleStatus() {
        isOnline = statusToggle.isSelected();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "UPDATE drivers SET is_online = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setBoolean(1, isOnline);
            stmt.setInt(2, Session.getDriverId());
            stmt.executeUpdate();
            
            updateStatusUI();
            if (isOnline) {
                loadAvailableRides();
            }
            
            // Refresh the table to update button states
            ridesTable.refresh();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void updateStatusUI() {
        if (isOnline) {
            statusToggle.setText("Online");
            statusToggle.setSelected(true);
            statusLabel.setText("Online");
            statusLabel.setStyle("-fx-fill: #51cf66; -fx-font-weight: bold;");
        } else {
            statusToggle.setText("Offline");
            statusToggle.setSelected(false);
            statusLabel.setText("Offline");
            statusLabel.setStyle("-fx-fill: #868e96; -fx-font-weight: bold;");
        }
    }
    
    private void loadStatistics() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Total rides
            String query = "SELECT COUNT(*) as count FROM rides WHERE driver_id = ? AND status = 'confirmed'";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getDriverId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                totalRidesLabel.setText(String.valueOf(rs.getInt("count")));
            }
            
            // Today's rides
            String todayQuery = "SELECT COUNT(*) as count FROM rides WHERE driver_id = ? " +
                              "AND DATE(created_at) = CURDATE() AND status = 'confirmed'";
            stmt = conn.prepareStatement(todayQuery);
            stmt.setInt(1, Session.getDriverId());
            rs = stmt.executeQuery();
            if (rs.next()) {
                todayRidesLabel.setText(String.valueOf(rs.getInt("count")));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadAvailableRides() {
        ridesList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT r.id, r.pickup_location, r.dropoff_location, r.pickup_time, r.fare, " +
                          "u.name as user_name FROM rides r " +
                          "JOIN users u ON r.user_id = u.id " +
                          "WHERE r.status = 'pending' AND r.driver_id IS NULL " +
                          "ORDER BY r.pickup_time ASC";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
            
            while (rs.next()) {
                String pickupTime = rs.getString("pickup_time");
                try {
                    Date date = inputFormat.parse(pickupTime);
                    pickupTime = outputFormat.format(date);
                } catch (Exception e) {
                    // Keep original if parsing fails
                }
                
                Ride ride = new Ride(
                    rs.getInt("id"),
                    0, 0,
                    rs.getString("user_name"),
                    "",
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    pickupTime,
                    "pending",
                    rs.getDouble("fare")
                );
                ridesList.add(ride);
            }
            
            notificationBadge.setText(String.valueOf(ridesList.size()));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void startTimestampUpdate() {
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");
                    timestampLabel.setText(sdf.format(new Date()));
                });
            }
        }, 0, 1000);
    }
    
    @FXML
    private void showDashboard() {
        setActiveButton(dashboardBtn);
        showPanel(dashboardPanel);
        loadStatistics();
        loadAvailableRides();
        loadMyRides();
    }
    
    @FXML
    private void showNotifications() {
        setActiveButton(notificationsBtn);
        showPanel(notificationsPanel);
        loadNotifications();
    }
    
    @FXML
    private void showHistory() {
        setActiveButton(historyBtn);
        showPanel(historyPanel);
        loadHistory();
    }
    
    @FXML
    private void showProfile() {
        setActiveButton(profileBtn);
        showPanel(profilePanel);
        loadProfile();
    }
    
    private void showPanel(VBox panelToShow) {
        dashboardPanel.setVisible(false);
        dashboardPanel.setManaged(false);
        notificationsPanel.setVisible(false);
        notificationsPanel.setManaged(false);
        historyPanel.setVisible(false);
        historyPanel.setManaged(false);
        profilePanel.setVisible(false);
        profilePanel.setManaged(false);
        
        panelToShow.setVisible(true);
        panelToShow.setManaged(true);
    }
    
    private void loadNotifications() {
        notificationsContainer.getChildren().clear();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Get driver ID
            String driverQuery = "SELECT id FROM drivers WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(driverQuery);
            stmt.setInt(1, Session.getUserId());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int driverId = rs.getInt("id");
                
                // Get recent ride notifications
                String query = "SELECT r.*, u.name as user_name " +
                             "FROM rides r " +
                             "JOIN users u ON r.user_id = u.id " +
                             "WHERE r.driver_id = ? " +
                             "ORDER BY r.pickup_time DESC LIMIT 10";
                
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, driverId);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    VBox notifBox = new VBox(5);
                    notifBox.setStyle("-fx-background-color: #252836; -fx-padding: 15; -fx-background-radius: 8;");
                    
                    Label title = new Label("🚗 Ride " + rs.getString("status").toUpperCase());
                    title.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
                    
                    Label details = new Label("Pickup: " + rs.getString("pickup_location") + " → " + rs.getString("dropoff_location"));
                    details.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 12px;");
                    
                    Label time = new Label("Time: " + rs.getString("pickup_time"));
                    time.setStyle("-fx-text-fill: #26a69a; -fx-font-size: 11px;");
                    
                    notifBox.getChildren().addAll(title, details, time);
                    notificationsContainer.getChildren().add(notifBox);
                }
                
                if (notificationsContainer.getChildren().isEmpty()) {
                    Label noNotif = new Label("No notifications yet");
                    noNotif.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 14px;");
                    notificationsContainer.getChildren().add(noNotif);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadHistory() {
        historyList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String filter = historyFilterCombo.getValue();
            
            // Get driver ID
            String driverQuery = "SELECT id FROM drivers WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(driverQuery);
            stmt.setInt(1, Session.getUserId());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int driverId = rs.getInt("id");
                
                String query = "SELECT r.*, u.name as user_name " +
                             "FROM rides r " +
                             "JOIN users u ON r.user_id = u.id " +
                             "WHERE r.driver_id = ?";
                
                if (filter != null && !filter.equals("All")) {
                    query += " AND r.status = ?";
                }
                
                query += " ORDER BY r.pickup_time DESC";
                
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, driverId);
                if (filter != null && !filter.equals("All")) {
                    stmt.setString(2, filter.toLowerCase());
                }
                
                rs = stmt.executeQuery();
                while (rs.next()) {
                    String pickupTime = rs.getString("pickup_time");
                    if (pickupTime == null) {
                        pickupTime = "N/A";
                    }
                    
                    Ride ride = new Ride(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        driverId,
                        rs.getString("user_name"),
                        Session.getUserName(),
                        rs.getString("pickup_location"),
                        rs.getString("dropoff_location"),
                        pickupTime,
                        rs.getString("status"),
                        rs.getDouble("fare")
                    );
                    historyList.add(ride);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadProfile() {
        profileNameField.setText(Session.getUserName());
        profileEmailField.setText(Session.getUserEmail());
        profileStatusField.setText(isOnline ? "Online" : "Offline");
        profilePasswordField.clear();
        profileMessageLabel.setText("");
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Get user data including phone and member since date
            String userQuery = "SELECT phone, created_at FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(userQuery);
            stmt.setInt(1, Session.getUserId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String phone = rs.getString("phone");
                profilePhoneField.setText(phone != null ? phone : "");
                String createdAt = rs.getString("created_at");
                profileMemberSinceField.setText(createdAt != null ? createdAt : "N/A");
            }
            
            // Get driver info and stats
            String driverQuery = "SELECT id, license_number, vehicle_number, vehicle_type FROM drivers WHERE user_id = ?";
            stmt = conn.prepareStatement(driverQuery);
            stmt.setInt(1, Session.getUserId());
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                int driverId = rs.getInt("id");
                
                // Set driver fields
                String license = rs.getString("license_number");
                String vehicleNo = rs.getString("vehicle_number");
                String vehicleType = rs.getString("vehicle_type");
                profileLicenseField.setText(license != null ? license : "");
                profileVehicleNoField.setText(vehicleNo != null ? vehicleNo : "");
                profileVehicleTypeField.setText(vehicleType != null ? vehicleType : "");
                
                // Get completed rides and earnings
                String statsQuery = "SELECT COUNT(*) as total, SUM(fare) as earned " +
                                  "FROM rides WHERE driver_id = ? AND status = 'completed'";
                stmt = conn.prepareStatement(statsQuery);
                stmt.setInt(1, driverId);
                rs = stmt.executeQuery();
                if (rs.next()) {
                    totalCompletedText.setText(String.valueOf(rs.getInt("total")));
                    double earned = rs.getDouble("earned");
                    totalEarnedText.setText(String.format("৳%.2f", earned));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Reset edit mode
        setEditMode(false);
    }
    
    @FXML
    private void handleEditProfile() {
        setEditMode(true);
    }
    
    @FXML
    private void handleCancelEdit() {
        loadProfile();
    }
    
    @FXML
    private void handleSaveProfile() {
        String name = profileNameField.getText().trim();
        String email = profileEmailField.getText().trim();
        String phone = profilePhoneField.getText().trim();
        String password = profilePasswordField.getText();
        String license = profileLicenseField.getText().trim();
        String vehicleNo = profileVehicleNoField.getText().trim();
        String vehicleType = profileVehicleTypeField.getText().trim();
        
        if (name.isEmpty() || email.isEmpty()) {
            profileMessageLabel.setText("Name and Email are required!");
            profileMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        
        if (license.isEmpty() || vehicleNo.isEmpty() || vehicleType.isEmpty()) {
            profileMessageLabel.setText("All driver fields are required!");
            profileMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Update users table
            String userQuery;
            PreparedStatement userStmt;
            
            if (!password.isEmpty()) {
                userQuery = "UPDATE users SET name = ?, email = ?, phone = ?, password = ? WHERE id = ?";
                userStmt = conn.prepareStatement(userQuery);
                userStmt.setString(1, name);
                userStmt.setString(2, email);
                userStmt.setString(3, phone);
                userStmt.setString(4, password);
                userStmt.setInt(5, Session.getUserId());
            } else {
                userQuery = "UPDATE users SET name = ?, email = ?, phone = ? WHERE id = ?";
                userStmt = conn.prepareStatement(userQuery);
                userStmt.setString(1, name);
                userStmt.setString(2, email);
                userStmt.setString(3, phone);
                userStmt.setInt(4, Session.getUserId());
            }
            
            int userAffected = userStmt.executeUpdate();
            
            // Update drivers table
            String driverQuery = "UPDATE drivers SET name = ?, email = ?, license_number = ?, vehicle_number = ?, vehicle_type = ? WHERE user_id = ?";
            PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
            driverStmt.setString(1, name);
            driverStmt.setString(2, email);
            driverStmt.setString(3, license);
            driverStmt.setString(4, vehicleNo);
            driverStmt.setString(5, vehicleType);
            driverStmt.setInt(6, Session.getUserId());
            
            int driverAffected = driverStmt.executeUpdate();
            
            if (userAffected > 0 || driverAffected > 0) {
                // Update session
                Session.setUserName(name);
                Session.setUserEmail(email);
                Session.setUserPhone(phone);
                
                // Update sidebar labels
                driverNameLabel.setText(name);
                driverEmailLabel.setText(email);
                
                profileMessageLabel.setText("Profile updated successfully!");
                profileMessageLabel.setStyle("-fx-text-fill: #51cf66;");
                
                setEditMode(false);
                profilePasswordField.clear();
            }
            
        } catch (Exception e) {
            profileMessageLabel.setText("Update failed: " + e.getMessage());
            profileMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            e.printStackTrace();
        }
    }
    
    private void setEditMode(boolean editMode) {
        isEditMode = editMode;
        
        profileNameField.setEditable(editMode);
        profileEmailField.setEditable(editMode);
        profilePhoneField.setEditable(editMode);
        profilePasswordField.setEditable(editMode);
        profileLicenseField.setEditable(editMode);
        profileVehicleNoField.setEditable(editMode);
        profileVehicleTypeField.setEditable(editMode);
        
        editProfileBtn.setVisible(!editMode);
        editProfileBtn.setManaged(!editMode);
        
        saveProfileBtn.setVisible(editMode);
        saveProfileBtn.setManaged(editMode);
        
        cancelEditBtn.setVisible(editMode);
        cancelEditBtn.setManaged(editMode);
        
        String editStyle = "-fx-background-color: #2d2d2d; -fx-border-color: #4a9eff;";
        
        if (editMode) {
            profileNameField.setStyle(editStyle);
            profileEmailField.setStyle(editStyle);
            profilePhoneField.setStyle(editStyle);
            profilePasswordField.setStyle(editStyle);
            profileLicenseField.setStyle(editStyle);
            profileVehicleNoField.setStyle(editStyle);
            profileVehicleTypeField.setStyle(editStyle);
        } else {
            profileNameField.setStyle("");
            profileEmailField.setStyle("");
            profilePhoneField.setStyle("");
            profilePasswordField.setStyle("");
            profileLicenseField.setStyle("");
            profileVehicleNoField.setStyle("");
            profileVehicleTypeField.setStyle("");
        }
    }
    
    private void setActiveButton(Button activeBtn) {
        dashboardBtn.getStyleClass().remove("nav-btn-active");
        notificationsBtn.getStyleClass().remove("nav-btn-active");
        historyBtn.getStyleClass().remove("nav-btn-active");
        profileBtn.getStyleClass().remove("nav-btn-active");
        activeBtn.getStyleClass().add("nav-btn-active");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @FXML
    private void handleLogout() {
        if (timer != null) {
            timer.cancel();
        }
        Session.clear();
        try {
            App.setRoot("login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

}
