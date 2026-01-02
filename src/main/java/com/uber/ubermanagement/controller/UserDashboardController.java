package com.uber.ubermanagement.controller;

import com.uber.ubermanagement.App;
import com.uber.ubermanagement.model.Ride;
import com.uber.ubermanagement.util.DatabaseConnection;
import com.uber.ubermanagement.util.Session;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class UserDashboardController {
    
    @FXML private Label userNameLabel;
    @FXML private Label userEmailLabel;
    @FXML private Label timestampLabel;
    
    @FXML private TextField pickupField;
    @FXML private TextField dropoffField;
    @FXML private TextField fareField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> timeCombo;
    
    @FXML private TableView<Ride> ridesTable;
    @FXML private TableColumn<Ride, String> dateColumn;
    @FXML private TableColumn<Ride, String> pickupColumn;
    @FXML private TableColumn<Ride, String> dropoffColumn;
    @FXML private TableColumn<Ride, Double> fareColumn;
    @FXML private TableColumn<Ride, String> statusColumn;
    @FXML private TableColumn<Ride, String> driverColumn;
    @FXML private TableColumn<Ride, Void> actionsColumn;
    
    @FXML private Button dashboardBtn;
    @FXML private Button historyBtn;
    @FXML private Button profileBtn;
    
    // Content Panels
    @FXML private VBox dashboardPanel;
    @FXML private VBox historyPanel;
    @FXML private VBox profilePanel;
    
    // History Panel Elements
    @FXML private ComboBox<String> historyFilterCombo;
    @FXML private TableView<Ride> historyTable;
    @FXML private TableColumn<Ride, String> historyDateColumn;
    @FXML private TableColumn<Ride, String> historyPickupColumn;
    @FXML private TableColumn<Ride, String> historyDropoffColumn;
    @FXML private TableColumn<Ride, Double> historyFareColumn;
    @FXML private TableColumn<Ride, String> historyStatusColumn;
    @FXML private TableColumn<Ride, String> historyDriverColumn;
    
    // Profile Panel Elements
    @FXML private TextField profileNameField;
    @FXML private TextField profileEmailField;
    @FXML private TextField profilePhoneField;
    @FXML private PasswordField profilePasswordField;
    @FXML private TextField profileTypeField;
    @FXML private TextField profileMemberSinceField;
    @FXML private Label profileMessageLabel;
    @FXML private Button editProfileBtn;
    @FXML private Button saveProfileBtn;
    @FXML private Button cancelEditBtn;
    @FXML private Label totalRidesText;
    @FXML private Label totalSpentText;
    
    private boolean isEditMode = false;
    
    private ObservableList<Ride> ridesList = FXCollections.observableArrayList();
    private ObservableList<Ride> historyList = FXCollections.observableArrayList();
    private Timer timer;
    
    @FXML
    public void initialize() {
        userNameLabel.setText(Session.getUserName());
        userEmailLabel.setText(Session.getUserEmail());
        
        // Populate time options
        populateTimeOptions();
        
        // Set default date to today
        datePicker.setValue(LocalDate.now());
        
        // Setup dashboard table columns
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        pickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        dropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        fareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        driverColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        addUserActionButtons();
        ridesTable.setItems(ridesList);
        
        // Setup history table columns
        historyDateColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        historyPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        historyDropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        historyFareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        historyStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        historyDriverColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        historyTable.setItems(historyList);
        
        // Setup history filter
        historyFilterCombo.getItems().addAll("All", "Pending", "Confirmed", "Completed", "Cancelled");
        historyFilterCombo.setValue("All");
        historyFilterCombo.setOnAction(e -> loadHistory());
        
        // Load data
        loadRecentRides();
        
        // Start timestamp update
        startTimestampUpdate();
    }
    
    private void populateTimeOptions() {
        ObservableList<String> times = FXCollections.observableArrayList();
        for (int hour = 0; hour < 24; hour++) {
            for (int minute = 0; minute < 60; minute += 30) {
                int displayHour = hour % 12;
                if (displayHour == 0) displayHour = 12;
                String amPm = hour < 12 ? "AM" : "PM";
                times.add(String.format("%02d:%02d %s", displayHour, minute, amPm));
            }
        }
        timeCombo.setItems(times);
    }
    
    @FXML
    private void handleBookRide() {
        String pickup = pickupField.getText().trim();
        String dropoff = dropoffField.getText().trim();
        LocalDate date = datePicker.getValue();
        String time = timeCombo.getValue();
        String fareText = fareField.getText().trim();
        
        if (pickup.isEmpty() || dropoff.isEmpty() || date == null || time == null) {
            showAlert("Error", "Please fill all fields");
            return;
        }
        
        double fare = 0.0;
        if (!fareText.isEmpty()) {
            try {
                fare = Double.parseDouble(fareText);
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid fare amount");
                return;
            }
        }
        
        try {
            // Convert 12-hour time to 24-hour format for database
            String time24Hour = convertTo24Hour(time);
            
            Connection conn = DatabaseConnection.getConnection();
            String query = "INSERT INTO rides (user_id, pickup_location, dropoff_location, pickup_time, status, fare) " +
                          "VALUES (?, ?, ?, ?, 'pending', ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getUserId());
            stmt.setString(2, pickup);
            stmt.setString(3, dropoff);
            stmt.setString(4, date + " " + time24Hour + ":00");
            stmt.setDouble(5, fare);
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                showAlert("Success", "Ride booked successfully!");
                pickupField.clear();
                dropoffField.clear();
                fareField.clear();
                timeCombo.setValue(null);
                loadRecentRides();
            }
            
        } catch (Exception e) {
            showAlert("Error", "Failed to book ride: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void addUserActionButtons() {
        javafx.util.Callback<TableColumn<Ride, Void>, TableCell<Ride, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button cancelBtn = new Button("Cancel");
                private final Button viewDriverBtn = new Button("View Driver");
                private final Button rateDriverBtn = new Button("Rate Driver");
                private final Button completeBtn = new Button("Complete Ride");
                
                {
                    cancelBtn.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white; " +
                                      "-fx-padding: 5 10; -fx-cursor: hand; -fx-font-size: 11px;");
                    cancelBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        cancelRide(ride);
                    });
                    
                    viewDriverBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white; " +
                                          "-fx-padding: 5 10; -fx-cursor: hand; -fx-font-size: 11px;");
                    viewDriverBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        showDriverDetails(ride);
                    });
                    
                    rateDriverBtn.setStyle("-fx-background-color: #ffd43b; -fx-text-fill: #1a1d29; " +
                                          "-fx-padding: 5 10; -fx-cursor: hand; -fx-font-size: 11px; -fx-font-weight: bold;");
                    rateDriverBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        showRatingDialog(ride);
                    });
                    
                    completeBtn.setStyle("-fx-background-color: #51cf66; -fx-text-fill: white; " +
                                        "-fx-padding: 5 10; -fx-cursor: hand; -fx-font-size: 11px; -fx-font-weight: bold;");
                    completeBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        completeRide(ride);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Ride ride = getTableView().getItems().get(getIndex());
                        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(5);
                        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);
                        
                        // Show appropriate buttons based on ride status
                        if ("completed".equalsIgnoreCase(ride.getStatus())) {
                            // Check if already rated
                            if (!isRideRated(ride.getId())) {
                                buttonBox.getChildren().add(rateDriverBtn);
                            }
                        } else if ("confirmed".equalsIgnoreCase(ride.getStatus())) {
                            buttonBox.getChildren().addAll(viewDriverBtn, completeBtn, cancelBtn);
                        } else if ("pending".equalsIgnoreCase(ride.getStatus())) {
                            buttonBox.getChildren().add(cancelBtn);
                        }
                        
                        setGraphic(buttonBox.getChildren().isEmpty() ? null : buttonBox);
                    }
                }
            };
        };
        actionsColumn.setCellFactory(cellFactory);
    }
    
    private boolean isRideRated(int rideId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT user_rating FROM rides WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, rideId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getObject("user_rating") != null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private void completeRide(Ride ride) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "UPDATE rides SET status = 'completed' WHERE id = ? AND user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, ride.getId());
            stmt.setInt(2, Session.getUserId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                showAlert("Success", "Ride completed! You can now rate your driver.");
                loadRecentRides();
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to complete ride: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void cancelRide(Ride ride) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "UPDATE rides SET status = 'cancelled' WHERE id = ? AND user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, ride.getId());
            stmt.setInt(2, Session.getUserId());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                showAlert("Success", "Ride cancelled successfully!");
                loadRecentRides();
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to cancel ride: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showDriverDetails(Ride ride) {
        if (ride.getDriverId() == 0) {
            showAlert("Info", "No driver assigned yet.");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT d.*, u.phone FROM drivers d " +
                          "JOIN users u ON d.user_id = u.id " +
                          "WHERE d.id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, ride.getDriverId());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Create styled dialog
                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setTitle("Driver Details");
                dialog.setHeaderText(null);
                
                // Apply dark theme styling
                DialogPane dialogPane = dialog.getDialogPane();
                dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
                dialogPane.setStyle("-fx-background-color: #252836;");
                
                // Create content
                VBox content = new VBox(20);
                content.setStyle("-fx-background-color: #252836; -fx-padding: 30;");
                content.setAlignment(javafx.geometry.Pos.TOP_CENTER);
                
                // Driver icon
                Label icon = new Label("🚗");
                icon.setStyle("-fx-font-size: 60px;");
                
                // Title
                Label title = new Label("Your Driver");
                title.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
                
                // Driver info container
                VBox infoBox = new VBox(15);
                infoBox.setStyle("-fx-background-color: #1a1d29; -fx-padding: 25; -fx-background-radius: 12; " +
                               "-fx-border-color: #3d4051; -fx-border-radius: 12; -fx-border-width: 1;");
                infoBox.setMaxWidth(450);
                
                // Driver details
                String driverName = rs.getString("name");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                String license = rs.getString("license_number");
                String vehicleNo = rs.getString("vehicle_number");
                String vehicleType = rs.getString("vehicle_type");
                double rating = rs.getDouble("rating");
                int totalRides = rs.getInt("total_rides");
                
                // Add info rows
                infoBox.getChildren().addAll(
                    createInfoRow("👤 Driver Name", driverName != null ? driverName : "N/A"),
                    createInfoRow("📧 Email", email != null ? email : "N/A"),
                    createInfoRow("📱 Phone", phone != null ? phone : "N/A"),
                    createInfoRow("🪪 License", license != null ? license : "N/A"),
                    createInfoRow("🚙 Vehicle", vehicleNo != null ? vehicleNo : "N/A"),
                    createInfoRow("🚗 Type", vehicleType != null ? vehicleType : "N/A"),
                    createInfoRow("⭐ Rating", String.format("%.2f / 5.00", rating)),
                    createInfoRow("🛣️ Total Rides", String.valueOf(totalRides))
                );
                
                content.getChildren().addAll(icon, title, infoBox);
                
                dialogPane.setContent(content);
                dialogPane.getButtonTypes().add(ButtonType.OK);
                
                // Style OK button
                Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
                okButton.setText("Close");
                okButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; " +
                                "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
                
                dialog.showAndWait();
            } else {
                showAlert("Error", "Driver information not found.");
            }
            
        } catch (Exception e) {
            showAlert("Error", "Failed to load driver details: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showRatingDialog(Ride ride) {
        if (ride.getDriverId() == 0) {
            showAlert("Info", "No driver assigned to this ride.");
            return;
        }
        
        // Create custom dialog
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Rate Your Driver");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create content
        VBox content = new VBox(25);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 40;");
        content.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        
        // Icon
        Label icon = new Label("⭐");
        icon.setStyle("-fx-font-size: 70px;");
        
        // Title
        Label title = new Label("How was your ride?");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        // Subtitle
        Label subtitle = new Label("Rate your experience with the driver");
        subtitle.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 14px;");
        
        // Star rating container
        javafx.scene.layout.HBox starsBox = new javafx.scene.layout.HBox(15);
        starsBox.setAlignment(javafx.geometry.Pos.CENTER);
        
        final int[] selectedRating = {0};
        Label[] stars = new Label[5];
        
        // Create interactive stars
        for (int i = 0; i < 5; i++) {
            final int rating = i + 1;
            Label star = new Label("★");
            star.setStyle("-fx-font-size: 50px; -fx-text-fill: #3d4051; -fx-cursor: hand;");
            stars[i] = star;
            
            // Hover effect
            star.setOnMouseEntered(e -> {
                for (int j = 0; j < 5; j++) {
                    if (j < rating) {
                        stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #ffd43b; -fx-cursor: hand;");
                    } else {
                        stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #3d4051; -fx-cursor: hand;");
                    }
                }
            });
            
            // Click to select
            star.setOnMouseClicked(e -> {
                selectedRating[0] = rating;
                for (int j = 0; j < 5; j++) {
                    if (j < rating) {
                        stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #ffd43b; -fx-cursor: hand;");
                    } else {
                        stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #3d4051; -fx-cursor: hand;");
                    }
                }
            });
            
            starsBox.getChildren().add(star);
        }
        
        // Reset on mouse exit
        starsBox.setOnMouseExited(e -> {
            for (int j = 0; j < 5; j++) {
                if (j < selectedRating[0]) {
                    stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #ffd43b; -fx-cursor: hand;");
                } else {
                    stars[j].setStyle("-fx-font-size: 50px; -fx-text-fill: #3d4051; -fx-cursor: hand;");
                }
            }
        });
        
        // Rating label
        Label ratingLabel = new Label("Select a rating");
        ratingLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 14px;");
        
        content.getChildren().addAll(icon, title, subtitle, starsBox, ratingLabel);
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button submitButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        submitButton.setText("Submit Rating");
        submitButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        // Show dialog and handle result
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (selectedRating[0] > 0) {
                    submitRating(ride, selectedRating[0]);
                } else {
                    showAlert("Error", "Please select a rating before submitting.");
                }
            }
        });
    }
    
    private void submitRating(Ride ride, int rating) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Update ride rating
            String updateRideQuery = "UPDATE rides SET user_rating = ? WHERE id = ?";
            PreparedStatement stmt1 = conn.prepareStatement(updateRideQuery);
            stmt1.setDouble(1, rating);
            stmt1.setInt(2, ride.getId());
            stmt1.executeUpdate();
            
            // Update driver's overall rating
            String updateDriverQuery = "UPDATE drivers SET rating = " +
                                      "(SELECT AVG(user_rating) FROM rides WHERE driver_id = ? AND user_rating IS NOT NULL) " +
                                      "WHERE id = ?";
            PreparedStatement stmt2 = conn.prepareStatement(updateDriverQuery);
            stmt2.setInt(1, ride.getDriverId());
            stmt2.setInt(2, ride.getDriverId());
            stmt2.executeUpdate();
            
            showAlert("Success", "Thank you for rating your driver! Your feedback helps improve our service.");
            loadRecentRides();
            
        } catch (Exception e) {
            showAlert("Error", "Failed to submit rating: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private javafx.scene.layout.HBox createInfoRow(String label, String value) {
        javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(15);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 14px; -fx-min-width: 140;");
        
        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        row.getChildren().addAll(labelText, valueText);
        return row;
    }
    
    private void loadRecentRides() {
        ridesList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT r.id, r.pickup_location, r.dropoff_location, r.pickup_time, " +
                          "r.status, r.fare, r.driver_id FROM rides r " +
                          "WHERE r.user_id = ? ORDER BY r.created_at DESC LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getUserId());
            ResultSet rs = stmt.executeQuery();
            
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
            
            while (rs.next()) {
                String pickupTime = rs.getString("pickup_time");
                try {
                    Date dateTime = inputFormat.parse(pickupTime);
                    pickupTime = outputFormat.format(dateTime);
                } catch (Exception e) {
                    // Keep original if parsing fails
                }
                
                int driverId = rs.getInt("driver_id");
                String driverName = (rs.wasNull() || driverId == 0) ? "Not Assigned" : "Driver Assigned";
                
                Ride ride = new Ride(
                    rs.getInt("id"),
                    Session.getUserId(),
                    driverId,
                    Session.getUserName(),
                    driverName,
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    pickupTime,
                    rs.getString("status"),
                    rs.getDouble("fare")
                );
                ridesList.add(ride);
            }
            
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
        loadRecentRides();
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
        historyPanel.setVisible(false);
        historyPanel.setManaged(false);
        profilePanel.setVisible(false);
        profilePanel.setManaged(false);
        
        panelToShow.setVisible(true);
        panelToShow.setManaged(true);
    }
    
    private void loadHistory() {
        historyList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String filter = historyFilterCombo.getValue();
            
            String query = "SELECT r.*, u.name as user_name, d.name as driver_name " +
                         "FROM rides r " +
                         "JOIN users u ON r.user_id = u.id " +
                         "LEFT JOIN drivers dr ON r.driver_id = dr.id " +
                         "LEFT JOIN users d ON dr.user_id = d.id " +
                         "WHERE r.user_id = ?";
            
            if (filter != null && !filter.equals("All")) {
                query += " AND r.status = ?";
            }
            
            query += " ORDER BY r.pickup_time DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Session.getUserId());
            if (filter != null && !filter.equals("All")) {
                stmt.setString(2, filter.toLowerCase());
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String pickupTime = rs.getString("pickup_time");
                if (pickupTime == null) {
                    pickupTime = "N/A";
                }
                
                int driverId = rs.getInt("driver_id");
                String driverName = (rs.wasNull() || driverId == 0) ? "Not Assigned" : rs.getString("driver_name");
                
                Ride ride = new Ride(
                    rs.getInt("id"),
                    Session.getUserId(),
                    driverId,
                    Session.getUserName(),
                    driverName,
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    pickupTime,
                    rs.getString("status"),
                    rs.getDouble("fare")
                );
                historyList.add(ride);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadProfile() {
        profileNameField.setText(Session.getUserName());
        profileEmailField.setText(Session.getUserEmail());
        profileTypeField.setText("User");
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
            
            // Get total rides
            String ridesQuery = "SELECT COUNT(*) as total, SUM(fare) as spent FROM rides WHERE user_id = ?";
            stmt = conn.prepareStatement(ridesQuery);
            stmt.setInt(1, Session.getUserId());
            rs = stmt.executeQuery();
            if (rs.next()) {
                totalRidesText.setText(String.valueOf(rs.getInt("total")));
                double spent = rs.getDouble("spent");
                totalSpentText.setText(String.format("৳%.2f", spent));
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
        
        if (name.isEmpty() || email.isEmpty()) {
            profileMessageLabel.setText("Name and Email are required!");
            profileMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            String query;
            PreparedStatement stmt;
            
            if (!password.isEmpty()) {
                // Update with password
                query = "UPDATE users SET name = ?, email = ?, phone = ?, password = ? WHERE id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, phone);
                stmt.setString(4, password);
                stmt.setInt(5, Session.getUserId());
            } else {
                // Update without password
                query = "UPDATE users SET name = ?, email = ?, phone = ? WHERE id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, phone);
                stmt.setInt(4, Session.getUserId());
            }
            
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                // Update session
                Session.setUserName(name);
                Session.setUserEmail(email);
                Session.setUserPhone(phone);
                
                // Update sidebar labels
                userNameLabel.setText(name);
                userEmailLabel.setText(email);
                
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
        
        editProfileBtn.setVisible(!editMode);
        editProfileBtn.setManaged(!editMode);
        
        saveProfileBtn.setVisible(editMode);
        saveProfileBtn.setManaged(editMode);
        
        cancelEditBtn.setVisible(editMode);
        cancelEditBtn.setManaged(editMode);
        
        if (editMode) {
            profileNameField.setStyle("-fx-background-color: #2d2d2d; -fx-border-color: #4a9eff;");
            profileEmailField.setStyle("-fx-background-color: #2d2d2d; -fx-border-color: #4a9eff;");
            profilePhoneField.setStyle("-fx-background-color: #2d2d2d; -fx-border-color: #4a9eff;");
            profilePasswordField.setStyle("-fx-background-color: #2d2d2d; -fx-border-color: #4a9eff;");
        } else {
            profileNameField.setStyle("");
            profileEmailField.setStyle("");
            profilePhoneField.setStyle("");
            profilePasswordField.setStyle("");
        }
    }
    
    private void setActiveButton(Button activeBtn) {
        dashboardBtn.getStyleClass().remove("nav-btn-active");
        historyBtn.getStyleClass().remove("nav-btn-active");
        profileBtn.getStyleClass().remove("nav-btn-active");
        activeBtn.getStyleClass().add("nav-btn-active");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(title.equals("Error") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private String convertTo24Hour(String time12Hour) {
        // Format: "HH:MM AM/PM"
        String[] parts = time12Hour.split(" ");
        String[] timeParts = parts[0].split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);
        String amPm = parts[1];
        
        if (amPm.equals("PM") && hour != 12) {
            hour += 12;
        } else if (amPm.equals("AM") && hour == 12) {
            hour = 0;
        }
        
        return String.format("%02d:%02d", hour, minute);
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
