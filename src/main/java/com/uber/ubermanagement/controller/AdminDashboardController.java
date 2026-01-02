package com.uber.ubermanagement.controller;

import com.uber.ubermanagement.App;
import com.uber.ubermanagement.model.Ride;
import com.uber.ubermanagement.model.User;
import com.uber.ubermanagement.model.Driver;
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
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class AdminDashboardController {
    
    @FXML private Label adminNameLabel;
    @FXML private Label timestampLabel;
    @FXML private Label totalUsersLabel;
    @FXML private Label totalDriversLabel;
    @FXML private Label totalRidesLabel;
    
    @FXML private TableView<Ride> ridesTable;
    @FXML private TableColumn<Ride, Integer> idColumn;
    @FXML private TableColumn<Ride, String> userColumn;
    @FXML private TableColumn<Ride, String> driverColumn;
    @FXML private TableColumn<Ride, String> fromColumn;
    @FXML private TableColumn<Ride, String> toColumn;
    @FXML private TableColumn<Ride, String> statusColumn;
    @FXML private TableColumn<Ride, Double> fareColumn;
    
    @FXML private Button dashboardBtn;
    @FXML private Button usersBtn;
    @FXML private Button driversBtn;
    @FXML private Button ridesBtn;
    
    // Content Panels
    @FXML private VBox dashboardPanel;
    @FXML private VBox usersPanel;
    @FXML private VBox driversPanel;
    @FXML private VBox ridesPanel;
    
    // Users Management
    @FXML private TextField userSearchField;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> userIdColumn;
    @FXML private TableColumn<User, String> userNameColumn;
    @FXML private TableColumn<User, String> userEmailColumn;
    @FXML private TableColumn<User, String> userPhoneColumn;
    @FXML private TableColumn<User, String> userCreatedColumn;
    @FXML private TableColumn<User, Void> userActionsColumn;
    
    // Drivers Management
    @FXML private TextField driverSearchField;
    @FXML private TableView<Driver> driversTable;
    @FXML private TableColumn<Driver, Integer> driverIdColumn;
    @FXML private TableColumn<Driver, String> driverNameColumn;
    @FXML private TableColumn<Driver, String> driverEmailColumn;
    @FXML private TableColumn<Driver, String> driverLicenseColumn;
    @FXML private TableColumn<Driver, String> driverVehicleNoColumn;
    @FXML private TableColumn<Driver, String> driverVehicleTypeColumn;
    @FXML private TableColumn<Driver, String> driverStatusColumn;
    @FXML private TableColumn<Driver, Void> driverActionsColumn;
    
    // Rides Management
    @FXML private TextField rideSearchField;
    @FXML private ComboBox<String> ridesFilterCombo;
    @FXML private TableView<Ride> allRidesTable;
    @FXML private TableColumn<Ride, Integer> rideIdColumn;
    @FXML private TableColumn<Ride, String> rideUserColumn;
    @FXML private TableColumn<Ride, String> rideDriverColumn;
    @FXML private TableColumn<Ride, String> ridePickupColumn;
    @FXML private TableColumn<Ride, String> rideDropoffColumn;
    @FXML private TableColumn<Ride, String> rideTimeColumn;
    @FXML private TableColumn<Ride, String> rideStatusColumn;
    @FXML private TableColumn<Ride, Double> rideFareColumn;
    @FXML private TableColumn<Ride, Void> rideActionsColumn;
    
    private ObservableList<Ride> ridesList = FXCollections.observableArrayList();
    private ObservableList<User> usersList = FXCollections.observableArrayList();
    private ObservableList<Driver> driversList = FXCollections.observableArrayList();
    private ObservableList<Ride> allRidesList = FXCollections.observableArrayList();
    
    // Filtered lists for search
    private ObservableList<User> filteredUsersList = FXCollections.observableArrayList();
    private ObservableList<Driver> filteredDriversList = FXCollections.observableArrayList();
    private ObservableList<Ride> filteredRidesList = FXCollections.observableArrayList();
    
    private Timer timer;
    
    @FXML
    public void initialize() {
        adminNameLabel.setText(Session.getUserName());
        
        // Setup dashboard table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        driverColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        fromColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        toColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        fareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        ridesTable.setItems(ridesList);
        
        // Setup users table
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        userEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        userPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        userCreatedColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        usersTable.setItems(usersList);
        
        // Setup drivers table
        driverIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        driverNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        driverEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        driverLicenseColumn.setCellValueFactory(new PropertyValueFactory<>("licenseNumber"));
        driverVehicleNoColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleNumber"));
        driverVehicleTypeColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        driverStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        addDriverActionButtons();
        driversTable.setItems(driversList);
        
        // Setup all rides table
        rideIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        rideUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        rideDriverColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        ridePickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupLocation"));
        rideDropoffColumn.setCellValueFactory(new PropertyValueFactory<>("dropoffLocation"));
        rideTimeColumn.setCellValueFactory(new PropertyValueFactory<>("pickupTime"));
        rideStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        rideFareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
        allRidesTable.setItems(allRidesList);
        
        // Setup rides filter
        ridesFilterCombo.getItems().addAll("All", "Pending", "Confirmed", "Completed", "Cancelled");
        ridesFilterCombo.setValue("All");
        ridesFilterCombo.setOnAction(e -> loadAllRides());
        
        // Setup search functionality
        setupSearchListeners();
        
        // Add action buttons
        addUserActionButtons();
        addRideActionButtons();
        
        // Load data
        loadStatistics();
        loadRecentRides();
        
        // Start timestamp update
        startTimestampUpdate();
    }
    
    private void setupSearchListeners() {
        // User search
        userSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterUsers(newValue);
        });
        
        // Driver search
        driverSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterDrivers(newValue);
        });
        
        // Ride search
        rideSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterRides(newValue);
        });
    }
    
    private void filterUsers(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            usersTable.setItems(usersList);
        } else {
            filteredUsersList.clear();
            String lowerCaseFilter = searchText.toLowerCase();
            
            for (User user : usersList) {
                if (user.getName().toLowerCase().contains(lowerCaseFilter) ||
                    user.getEmail().toLowerCase().contains(lowerCaseFilter) ||
                    (user.getPhone() != null && user.getPhone().toLowerCase().contains(lowerCaseFilter))) {
                    filteredUsersList.add(user);
                }
            }
            usersTable.setItems(filteredUsersList);
        }
    }
    
    private void filterDrivers(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            driversTable.setItems(driversList);
        } else {
            filteredDriversList.clear();
            String lowerCaseFilter = searchText.toLowerCase();
            
            for (Driver driver : driversList) {
                if (driver.getName().toLowerCase().contains(lowerCaseFilter) ||
                    driver.getEmail().toLowerCase().contains(lowerCaseFilter) ||
                    (driver.getLicenseNumber() != null && driver.getLicenseNumber().toLowerCase().contains(lowerCaseFilter)) ||
                    (driver.getVehicleNumber() != null && driver.getVehicleNumber().toLowerCase().contains(lowerCaseFilter)) ||
                    (driver.getVehicleType() != null && driver.getVehicleType().toLowerCase().contains(lowerCaseFilter))) {
                    filteredDriversList.add(driver);
                }
            }
            driversTable.setItems(filteredDriversList);
        }
    }
    
    private void filterRides(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            allRidesTable.setItems(allRidesList);
        } else {
            filteredRidesList.clear();
            String lowerCaseFilter = searchText.toLowerCase();
            
            for (Ride ride : allRidesList) {
                if ((ride.getUserName() != null && ride.getUserName().toLowerCase().contains(lowerCaseFilter)) ||
                    (ride.getDriverName() != null && ride.getDriverName().toLowerCase().contains(lowerCaseFilter)) ||
                    (ride.getPickupLocation() != null && ride.getPickupLocation().toLowerCase().contains(lowerCaseFilter)) ||
                    (ride.getDropoffLocation() != null && ride.getDropoffLocation().toLowerCase().contains(lowerCaseFilter)) ||
                    (ride.getStatus() != null && ride.getStatus().toLowerCase().contains(lowerCaseFilter)) ||
                    String.valueOf(ride.getId()).contains(lowerCaseFilter)) {
                    filteredRidesList.add(ride);
                }
            }
            allRidesTable.setItems(filteredRidesList);
        }
    }
    
    private void addUserActionButtons() {
        Callback<TableColumn<User, Void>, TableCell<User, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button editBtn = new Button("Edit");
                private final Button deleteBtn = new Button("Delete");
                private final HBox pane = new HBox(5, editBtn, deleteBtn);
                
                {
                    editBtn.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10;");
                    deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10;");
                    pane.setAlignment(Pos.CENTER);
                    
                    editBtn.setOnAction(event -> {
                        User user = getTableView().getItems().get(getIndex());
                        handleEditUser(user);
                    });
                    
                    deleteBtn.setOnAction(event -> {
                        User user = getTableView().getItems().get(getIndex());
                        handleDeleteUser(user);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : pane);
                }
            };
        };
        userActionsColumn.setCellFactory(cellFactory);
    }
    
    private void addDriverActionButtons() {
        Callback<TableColumn<Driver, Void>, TableCell<Driver, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button editBtn = new Button("Edit");
                private final Button deleteBtn = new Button("Delete");
                private final HBox pane = new HBox(5, editBtn, deleteBtn);
                
                {
                    editBtn.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10; -fx-cursor: hand;");
                    deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10; -fx-cursor: hand;");
                    pane.setAlignment(Pos.CENTER);
                    
                    editBtn.setOnAction(event -> {
                        Driver driver = getTableView().getItems().get(getIndex());
                        handleEditDriver(driver);
                    });
                    
                    deleteBtn.setOnAction(event -> {
                        Driver driver = getTableView().getItems().get(getIndex());
                        handleDeleteDriver(driver);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : pane);
                }
            };
        };
        driverActionsColumn.setCellFactory(cellFactory);
    }
    
    @FXML
    private void handleAddUser() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create styled form
        VBox content = new VBox(15);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 25;");
        
        // Title
        Label title = new Label("👤  Add New User");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Enter user details below");
        subtitle.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        // Form fields with styling
        String fieldStyle = "-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 12 15; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;";
        String labelStyle = "-fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-font-weight: bold;";
        
        TextField nameField = new TextField();
        nameField.setPromptText("Enter name");
        nameField.setStyle(fieldStyle);
        
        TextField emailField = new TextField();
        emailField.setPromptText("Enter email");
        emailField.setStyle(fieldStyle);
        
        TextField passwordField = new TextField();
        passwordField.setPromptText("Enter password");
        passwordField.setStyle(fieldStyle);
        
        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");
        phoneField.setStyle(fieldStyle);
        
        // Labels
        Label nameLbl = new Label("Name");
        nameLbl.setStyle(labelStyle);
        Label emailLbl = new Label("Email");
        emailLbl.setStyle(labelStyle);
        Label passLbl = new Label("Password");
        passLbl.setStyle(labelStyle);
        Label phoneLbl = new Label("Phone");
        phoneLbl.setStyle(labelStyle);
        
        content.getChildren().addAll(
            title, subtitle,
            nameLbl, nameField,
            emailLbl, emailField,
            passLbl, passwordField,
            phoneLbl, phoneField
        );
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Add User");
        okButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = passwordField.getText().trim();
                String phone = phoneField.getText().trim();
                
                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    showAlert("Error", "Name, email and password are required!");
                    return;
                }
                
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    String query = "INSERT INTO users (name, email, password, phone, user_type) VALUES (?, ?, ?, ?, 'user')";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, name);
                    stmt.setString(2, email);
                    stmt.setString(3, password);
                    stmt.setString(4, phone);
                    stmt.executeUpdate();
                    
                    loadUsers();
                    loadStatistics();
                    showAlert("Success", "User added successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to add user: " + e.getMessage());
                }
            }
        });
    }
    
    @FXML
    private void handleAddDriver() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Driver");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create styled form with ScrollPane for many fields
        VBox content = new VBox(12);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 25;");
        
        // Title
        Label title = new Label("🚗  Add New Driver");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Enter driver and vehicle details");
        subtitle.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        // Form fields with styling
        String fieldStyle = "-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 10 12; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;";
        String labelStyle = "-fx-text-fill: #a0a0a0; -fx-font-size: 12px; -fx-font-weight: bold;";
        
        TextField nameField = new TextField();
        nameField.setPromptText("Enter name");
        nameField.setStyle(fieldStyle);
        
        TextField emailField = new TextField();
        emailField.setPromptText("Enter email");
        emailField.setStyle(fieldStyle);
        
        TextField passwordField = new TextField();
        passwordField.setPromptText("Enter password");
        passwordField.setStyle(fieldStyle);
        
        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");
        phoneField.setStyle(fieldStyle);
        
        TextField licenseField = new TextField();
        licenseField.setPromptText("Enter license number");
        licenseField.setStyle(fieldStyle);
        
        TextField vehicleNoField = new TextField();
        vehicleNoField.setPromptText("Enter vehicle number");
        vehicleNoField.setStyle(fieldStyle);
        
        TextField vehicleTypeField = new TextField();
        vehicleTypeField.setPromptText("e.g., Sedan, SUV, Bike");
        vehicleTypeField.setStyle(fieldStyle);
        
        // Labels
        Label nameLbl = new Label("Name"); nameLbl.setStyle(labelStyle);
        Label emailLbl = new Label("Email"); emailLbl.setStyle(labelStyle);
        Label passLbl = new Label("Password"); passLbl.setStyle(labelStyle);
        Label phoneLbl = new Label("Phone"); phoneLbl.setStyle(labelStyle);
        Label licenseLbl = new Label("License Number"); licenseLbl.setStyle(labelStyle);
        Label vehicleNoLbl = new Label("Vehicle Number"); vehicleNoLbl.setStyle(labelStyle);
        Label vehicleTypeLbl = new Label("Vehicle Type"); vehicleTypeLbl.setStyle(labelStyle);
        
        content.getChildren().addAll(
            title, subtitle,
            nameLbl, nameField,
            emailLbl, emailField,
            passLbl, passwordField,
            phoneLbl, phoneField,
            licenseLbl, licenseField,
            vehicleNoLbl, vehicleNoField,
            vehicleTypeLbl, vehicleTypeField
        );
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #252836; -fx-background-color: #252836;");
        scrollPane.setPrefHeight(450);
        
        dialogPane.setContent(scrollPane);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Add Driver");
        okButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = passwordField.getText().trim();
                String phone = phoneField.getText().trim();
                String license = licenseField.getText().trim();
                String vehicleNo = vehicleNoField.getText().trim();
                String vehicleType = vehicleTypeField.getText().trim();
                
                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    showAlert("Error", "Name, email and password are required!");
                    return;
                }
                
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    
                    // First create user
                    String userQuery = "INSERT INTO users (name, email, password, phone, user_type) VALUES (?, ?, ?, ?, 'driver')";
                    PreparedStatement userStmt = conn.prepareStatement(userQuery, java.sql.Statement.RETURN_GENERATED_KEYS);
                    userStmt.setString(1, name);
                    userStmt.setString(2, email);
                    userStmt.setString(3, password);
                    userStmt.setString(4, phone);
                    userStmt.executeUpdate();
                    
                    ResultSet keys = userStmt.getGeneratedKeys();
                    if (keys.next()) {
                        int userId = keys.getInt(1);
                        
                        // Then create driver
                        String driverQuery = "INSERT INTO drivers (user_id, name, email, license_number, vehicle_number, vehicle_type) VALUES (?, ?, ?, ?, ?, ?)";
                        PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
                        driverStmt.setInt(1, userId);
                        driverStmt.setString(2, name);
                        driverStmt.setString(3, email);
                        driverStmt.setString(4, license);
                        driverStmt.setString(5, vehicleNo);
                        driverStmt.setString(6, vehicleType);
                        driverStmt.executeUpdate();
                    }
                    
                    loadDrivers();
                    loadStatistics();
                    showAlert("Success", "Driver added successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to add driver: " + e.getMessage());
                }
            }
        });
    }
    
    private void handleEditDriver(Driver driver) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Driver");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create styled form
        VBox content = new VBox(12);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 25;");
        
        // Title
        Label title = new Label("✏️  Edit Driver");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Update driver information");
        subtitle.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        // Form fields with styling
        String fieldStyle = "-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 10 12; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;";
        String labelStyle = "-fx-text-fill: #a0a0a0; -fx-font-size: 12px; -fx-font-weight: bold;";
        
        TextField nameField = new TextField(driver.getName());
        nameField.setStyle(fieldStyle);
        
        TextField emailField = new TextField(driver.getEmail());
        emailField.setStyle(fieldStyle);
        
        TextField licenseField = new TextField(driver.getLicenseNumber() != null ? driver.getLicenseNumber() : "");
        licenseField.setPromptText("License number");
        licenseField.setStyle(fieldStyle);
        
        TextField vehicleNoField = new TextField(driver.getVehicleNumber() != null ? driver.getVehicleNumber() : "");
        vehicleNoField.setPromptText("Vehicle number");
        vehicleNoField.setStyle(fieldStyle);
        
        TextField vehicleTypeField = new TextField(driver.getVehicleType() != null ? driver.getVehicleType() : "");
        vehicleTypeField.setPromptText("Vehicle type");
        vehicleTypeField.setStyle(fieldStyle);
        
        // Labels
        Label nameLbl = new Label("Name"); nameLbl.setStyle(labelStyle);
        Label emailLbl = new Label("Email"); emailLbl.setStyle(labelStyle);
        Label licenseLbl = new Label("License Number"); licenseLbl.setStyle(labelStyle);
        Label vehicleNoLbl = new Label("Vehicle Number"); vehicleNoLbl.setStyle(labelStyle);
        Label vehicleTypeLbl = new Label("Vehicle Type"); vehicleTypeLbl.setStyle(labelStyle);
        
        content.getChildren().addAll(
            title, subtitle,
            nameLbl, nameField,
            emailLbl, emailField,
            licenseLbl, licenseField,
            vehicleNoLbl, vehicleNoField,
            vehicleTypeLbl, vehicleTypeField
        );
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Save Changes");
        okButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String license = licenseField.getText().trim();
                String vehicleNo = vehicleNoField.getText().trim();
                String vehicleType = vehicleTypeField.getText().trim();
                
                if (name.isEmpty() || email.isEmpty()) {
                    showAlert("Error", "Name and email are required!");
                    return;
                }
                
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    
                    // Update drivers table
                    String driverQuery = "UPDATE drivers SET name = ?, email = ?, license_number = ?, vehicle_number = ?, vehicle_type = ? WHERE id = ?";
                    PreparedStatement driverStmt = conn.prepareStatement(driverQuery);
                    driverStmt.setString(1, name);
                    driverStmt.setString(2, email);
                    driverStmt.setString(3, license);
                    driverStmt.setString(4, vehicleNo);
                    driverStmt.setString(5, vehicleType);
                    driverStmt.setInt(6, driver.getId());
                    driverStmt.executeUpdate();
                    
                    // Also update users table
                    String userQuery = "UPDATE users SET name = ?, email = ? WHERE id = (SELECT user_id FROM drivers WHERE id = ?)";
                    PreparedStatement userStmt = conn.prepareStatement(userQuery);
                    userStmt.setString(1, name);
                    userStmt.setString(2, email);
                    userStmt.setInt(3, driver.getId());
                    userStmt.executeUpdate();
                    
                    loadDrivers();
                    showAlert("Success", "Driver updated successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to update driver: " + e.getMessage());
                }
            }
        });
    }
    
    private void handleDeleteDriver(Driver driver) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete Driver");
        confirmDialog.setHeaderText("Delete driver: " + driver.getName());
        confirmDialog.setContentText("Are you sure? This will delete the driver and their user account.");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    
                    // First get the user_id for this driver
                    String getUserIdQuery = "SELECT user_id FROM drivers WHERE id = ?";
                    PreparedStatement getStmt = conn.prepareStatement(getUserIdQuery);
                    getStmt.setInt(1, driver.getId());
                    ResultSet rs = getStmt.executeQuery();
                    
                    if (rs.next()) {
                        int userId = rs.getInt("user_id");
                        
                        // Delete from users table (CASCADE will delete from drivers)
                        String deleteQuery = "DELETE FROM users WHERE id = ?";
                        PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
                        deleteStmt.setInt(1, userId);
                        deleteStmt.executeUpdate();
                        
                        driversList.remove(driver);
                        loadStatistics();
                        showAlert("Success", "Driver deleted successfully!");
                    }
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete driver: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }
    
    private void addRideActionButtons() {
        Callback<TableColumn<Ride, Void>, TableCell<Ride, Void>> cellFactory = param -> {
            return new TableCell<>() {
                private final Button editBtn = new Button("Edit");
                private final Button deleteBtn = new Button("Delete");
                private final HBox pane = new HBox(5, editBtn, deleteBtn);
                
                {
                    editBtn.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10;");
                    deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 5 10;");
                    pane.setAlignment(Pos.CENTER);
                    
                    editBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        handleEditRide(ride);
                    });
                    
                    deleteBtn.setOnAction(event -> {
                        Ride ride = getTableView().getItems().get(getIndex());
                        handleDeleteRide(ride);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : pane);
                }
            };
        };
        rideActionsColumn.setCellFactory(cellFactory);
    }
    
    private void handleEditUser(User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling to dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create styled form
        VBox content = new VBox(15);
        content.getStyleClass().add("dialog-form");
        content.setStyle("-fx-background-color: #252836; -fx-padding: 25;");
        
        // Title
        Label title = new Label("✏️  Edit User");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Update user information below");
        subtitle.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        // Form fields with styling
        TextField nameField = new TextField(user.getName());
        nameField.setPromptText("Enter name");
        nameField.setStyle("-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 12 15; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;");
        
        TextField emailField = new TextField(user.getEmail());
        emailField.setPromptText("Enter email");
        emailField.setStyle("-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 12 15; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;");
        
        TextField passwordField = new TextField();
        passwordField.setPromptText("Leave blank to keep current");
        passwordField.setStyle("-fx-background-color: #1a1d29; -fx-text-fill: white; -fx-prompt-text-fill: #6c757d; -fx-padding: 12 15; -fx-border-color: #3d4051; -fx-border-radius: 6; -fx-background-radius: 6;");
        
        // Labels
        Label nameLbl = new Label("Name");
        nameLbl.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label emailLbl = new Label("Email");
        emailLbl.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label passLbl = new Label("New Password (optional)");
        passLbl.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-font-weight: bold;");
        
        content.getChildren().addAll(
            title, subtitle,
            nameLbl, nameField,
            emailLbl, emailField,
            passLbl, passwordField
        );
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Save Changes");
        okButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = passwordField.getText().trim();
                
                if (name.isEmpty() || email.isEmpty()) {
                    showAlert("Error", "Name and email are required!");
                    return;
                }
                
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    String query;
                    PreparedStatement stmt;
                    
                    if (password.isEmpty()) {
                        query = "UPDATE users SET name = ?, email = ? WHERE id = ?";
                        stmt = conn.prepareStatement(query);
                        stmt.setString(1, name);
                        stmt.setString(2, email);
                        stmt.setInt(3, user.getId());
                    } else {
                        query = "UPDATE users SET name = ?, email = ?, password = ? WHERE id = ?";
                        stmt = conn.prepareStatement(query);
                        stmt.setString(1, name);
                        stmt.setString(2, email);
                        stmt.setString(3, password);
                        stmt.setInt(4, user.getId());
                    }
                    stmt.executeUpdate();
                    
                    loadUsers();
                    showAlert("Success", "User updated successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to update user: " + e.getMessage());
                }
            }
        });
    }
    
    private void handleDeleteUser(User user) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete User");
        confirmDialog.setHeaderText("Delete user: " + user.getName());
        confirmDialog.setContentText("Are you sure? This will delete all related data.");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    String query = "DELETE FROM users WHERE id = ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setInt(1, user.getId());
                    stmt.executeUpdate();
                    
                    usersList.remove(user);
                    showAlert("Success", "User deleted successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete user: " + e.getMessage());
                }
            }
        });
    }
    
    private void handleEditRide(Ride ride) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Ride");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create content
        VBox content = new VBox(20);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 30;");
        content.setPrefWidth(500);
        
        // Title
        Label title = new Label("Edit Ride #" + ride.getId());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        // Form container
        VBox formBox = new VBox(15);
        formBox.setStyle("-fx-background-color: #1a1d29; -fx-padding: 25; -fx-background-radius: 12; " +
                       "-fx-border-color: #3d4051; -fx-border-radius: 12; -fx-border-width: 1;");
        
        // User selection
        Label userLabel = new Label("User:");
        userLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> userCombo = new ComboBox<>();
        userCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        userCombo.setPrefWidth(Double.MAX_VALUE);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT id, name FROM users WHERE user_type = 'user'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                userCombo.getItems().add(rs.getInt("id") + " - " + rs.getString("name"));
            }
            userCombo.setValue(ride.getUserId() + " - " + ride.getUserName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Driver selection
        Label driverLabel = new Label("Driver:");
        driverLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> driverCombo = new ComboBox<>();
        driverCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        driverCombo.setPrefWidth(Double.MAX_VALUE);
        driverCombo.getItems().add("0 - Not Assigned");
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT d.id, d.name FROM drivers d";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                driverCombo.getItems().add(rs.getInt("id") + " - " + rs.getString("name"));
            }
            
            if (ride.getDriverId() == 0) {
                driverCombo.setValue("0 - Not Assigned");
            } else {
                driverCombo.setValue(ride.getDriverId() + " - " + ride.getDriverName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Pickup location
        Label pickupLabel = new Label("Pickup Location:");
        pickupLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField pickupField = new TextField(ride.getPickupLocation());
        pickupField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                           "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                           "-fx-border-radius: 6; -fx-border-width: 1;");
        pickupField.setPrefWidth(Double.MAX_VALUE);
        
        // Dropoff location
        Label dropoffLabel = new Label("Dropoff Location:");
        dropoffLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField dropoffField = new TextField(ride.getDropoffLocation());
        dropoffField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                            "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                            "-fx-border-radius: 6; -fx-border-width: 1;");
        dropoffField.setPrefWidth(Double.MAX_VALUE);
        
        // Status selection
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("pending", "confirmed", "completed", "cancelled");
        statusCombo.setValue(ride.getStatus());
        statusCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        statusCombo.setPrefWidth(Double.MAX_VALUE);
        
        // Fare
        Label fareLabel = new Label("Fare ($):");
        fareLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField fareField = new TextField(String.valueOf(ride.getFare()));
        fareField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                         "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                         "-fx-border-radius: 6; -fx-border-width: 1;");
        fareField.setPrefWidth(Double.MAX_VALUE);
        
        // Add all fields to form
        formBox.getChildren().addAll(
            userLabel, userCombo,
            driverLabel, driverCombo,
            pickupLabel, pickupField,
            dropoffLabel, dropoffField,
            statusLabel, statusCombo,
            fareLabel, fareField
        );
        
        content.getChildren().addAll(title, formBox);
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button saveButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        saveButton.setText("Save Changes");
        saveButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; " +
                          "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        // Show dialog and handle result
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Parse user ID
                    String userSelection = userCombo.getValue();
                    int userId = Integer.parseInt(userSelection.split(" - ")[0]);
                    
                    // Parse driver ID
                    String driverSelection = driverCombo.getValue();
                    int driverId = Integer.parseInt(driverSelection.split(" - ")[0]);
                    
                    // Parse fare
                    double fare = Double.parseDouble(fareField.getText());
                    
                    // Update database
                    Connection conn = DatabaseConnection.getConnection();
                    String query = "UPDATE rides SET user_id = ?, driver_id = ?, pickup_location = ?, " +
                                 "dropoff_location = ?, status = ?, fare = ? WHERE id = ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setInt(1, userId);
                    
                    if (driverId == 0) {
                        stmt.setNull(2, java.sql.Types.INTEGER);
                    } else {
                        stmt.setInt(2, driverId);
                    }
                    
                    stmt.setString(3, pickupField.getText());
                    stmt.setString(4, dropoffField.getText());
                    stmt.setString(5, statusCombo.getValue());
                    stmt.setDouble(6, fare);
                    stmt.setInt(7, ride.getId());
                    
                    stmt.executeUpdate();
                    
                    // Refresh table
                    loadAllRides();
                    showAlert("Success", "Ride updated successfully!");
                    
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid fare amount. Please enter a valid number.");
                } catch (Exception e) {
                    showAlert("Error", "Failed to update ride: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }
    
    private void handleDeleteRide(Ride ride) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete Ride");
        confirmDialog.setHeaderText("Delete ride #" + ride.getId());
        confirmDialog.setContentText("Are you sure?");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DatabaseConnection.getConnection();
                    String query = "DELETE FROM rides WHERE id = ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setInt(1, ride.getId());
                    stmt.executeUpdate();
                    
                    allRidesList.remove(ride);
                    showAlert("Success", "Ride deleted successfully!");
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete ride: " + e.getMessage());
                }
            }
        });
    }
    
    @FXML
    private void handleCreateRide() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New Ride");
        dialog.setHeaderText(null);
        
        // Apply dark theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/uber/ubermanagement/styles.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: #252836;");
        
        // Create content
        VBox content = new VBox(20);
        content.setStyle("-fx-background-color: #252836; -fx-padding: 30;");
        content.setPrefWidth(500);
        
        // Title
        Label title = new Label("Create New Ride");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        // Form container
        VBox formBox = new VBox(15);
        formBox.setStyle("-fx-background-color: #1a1d29; -fx-padding: 25; -fx-background-radius: 12; " +
                       "-fx-border-color: #3d4051; -fx-border-radius: 12; -fx-border-width: 1;");
        
        // User selection
        Label userLabel = new Label("User: *");
        userLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> userCombo = new ComboBox<>();
        userCombo.setPromptText("Select user");
        userCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        userCombo.setPrefWidth(Double.MAX_VALUE);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT id, name FROM users WHERE user_type = 'user'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                userCombo.getItems().add(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Driver selection
        Label driverLabel = new Label("Driver:");
        driverLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> driverCombo = new ComboBox<>();
        driverCombo.setPromptText("Select driver (optional)");
        driverCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        driverCombo.setPrefWidth(Double.MAX_VALUE);
        driverCombo.getItems().add("0 - Not Assigned");
        driverCombo.setValue("0 - Not Assigned");
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT d.id, d.name FROM drivers d";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                driverCombo.getItems().add(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Pickup location
        Label pickupLabel = new Label("Pickup Location: *");
        pickupLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField pickupField = new TextField();
        pickupField.setPromptText("Enter pickup location");
        pickupField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                           "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                           "-fx-border-radius: 6; -fx-border-width: 1;");
        pickupField.setPrefWidth(Double.MAX_VALUE);
        
        // Dropoff location
        Label dropoffLabel = new Label("Dropoff Location: *");
        dropoffLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField dropoffField = new TextField();
        dropoffField.setPromptText("Enter dropoff location");
        dropoffField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                            "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                            "-fx-border-radius: 6; -fx-border-width: 1;");
        dropoffField.setPrefWidth(Double.MAX_VALUE);
        
        // Pickup time
        Label timeLabel = new Label("Pickup Time: *");
        timeLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField timeField = new TextField();
        timeField.setPromptText("YYYY-MM-DD HH:MM:SS");
        timeField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                         "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                         "-fx-border-radius: 6; -fx-border-width: 1;");
        timeField.setPrefWidth(Double.MAX_VALUE);
        
        // Set default to current time + 1 hour
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR, 1);
        timeField.setText(sdf.format(cal.getTime()));
        
        // Status selection
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("pending", "confirmed", "completed", "cancelled");
        statusCombo.setValue("pending");
        statusCombo.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px;");
        statusCombo.setPrefWidth(Double.MAX_VALUE);
        
        // Fare
        Label fareLabel = new Label("Fare ($): *");
        fareLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        
        TextField fareField = new TextField("10.00");
        fareField.setPromptText("Enter fare amount");
        fareField.setStyle("-fx-background-color: #252836; -fx-text-fill: white; -fx-font-size: 13px; " +
                         "-fx-padding: 10; -fx-background-radius: 6; -fx-border-color: #3d4051; " +
                         "-fx-border-radius: 6; -fx-border-width: 1;");
        fareField.setPrefWidth(Double.MAX_VALUE);
        
        // Add all fields to form
        formBox.getChildren().addAll(
            userLabel, userCombo,
            driverLabel, driverCombo,
            pickupLabel, pickupField,
            dropoffLabel, dropoffField,
            timeLabel, timeField,
            statusLabel, statusCombo,
            fareLabel, fareField
        );
        
        content.getChildren().addAll(title, formBox);
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Style buttons
        Button createButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        createButton.setText("Create Ride");
        createButton.setStyle("-fx-background-color: #26a69a; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle("-fx-background-color: #3d4051; -fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-padding: 12 30; -fx-background-radius: 6; -fx-cursor: hand;");
        
        // Show dialog and handle result
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Validate required fields
                    if (userCombo.getValue() == null || userCombo.getValue().isEmpty()) {
                        showAlert("Error", "Please select a user.");
                        return;
                    }
                    
                    if (pickupField.getText().trim().isEmpty()) {
                        showAlert("Error", "Please enter pickup location.");
                        return;
                    }
                    
                    if (dropoffField.getText().trim().isEmpty()) {
                        showAlert("Error", "Please enter dropoff location.");
                        return;
                    }
                    
                    if (timeField.getText().trim().isEmpty()) {
                        showAlert("Error", "Please enter pickup time.");
                        return;
                    }
                    
                    // Parse user ID
                    String userSelection = userCombo.getValue();
                    int userId = Integer.parseInt(userSelection.split(" - ")[0]);
                    
                    // Parse driver ID
                    String driverSelection = driverCombo.getValue();
                    int driverId = Integer.parseInt(driverSelection.split(" - ")[0]);
                    
                    // Parse fare
                    double fare = Double.parseDouble(fareField.getText());
                    
                    // Insert into database
                    Connection conn = DatabaseConnection.getConnection();
                    String query = "INSERT INTO rides (user_id, driver_id, pickup_location, dropoff_location, " +
                                 "pickup_time, status, fare) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setInt(1, userId);
                    
                    if (driverId == 0) {
                        stmt.setNull(2, java.sql.Types.INTEGER);
                    } else {
                        stmt.setInt(2, driverId);
                    }
                    
                    stmt.setString(3, pickupField.getText().trim());
                    stmt.setString(4, dropoffField.getText().trim());
                    stmt.setString(5, timeField.getText().trim());
                    stmt.setString(6, statusCombo.getValue());
                    stmt.setDouble(7, fare);
                    
                    stmt.executeUpdate();
                    
                    // Refresh table
                    loadAllRides();
                    loadStatistics();
                    showAlert("Success", "Ride created successfully!");
                    
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid fare amount. Please enter a valid number.");
                } catch (Exception e) {
                    showAlert("Error", "Failed to create ride: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(title.equals("Error") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void loadStatistics() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Total users
            String userQuery = "SELECT COUNT(*) as count FROM users WHERE user_type = 'user'";
            PreparedStatement stmt = conn.prepareStatement(userQuery);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                totalUsersLabel.setText(String.valueOf(rs.getInt("count")));
            }
            
            // Total drivers
            String driverQuery = "SELECT COUNT(*) as count FROM drivers";
            stmt = conn.prepareStatement(driverQuery);
            rs = stmt.executeQuery();
            if (rs.next()) {
                totalDriversLabel.setText(String.valueOf(rs.getInt("count")));
            }
            
            // Total rides
            String rideQuery = "SELECT COUNT(*) as count FROM rides";
            stmt = conn.prepareStatement(rideQuery);
            rs = stmt.executeQuery();
            if (rs.next()) {
                totalRidesLabel.setText(String.valueOf(rs.getInt("count")));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadRecentRides() {
        ridesList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT r.id, r.pickup_location, r.dropoff_location, r.status, r.fare, " +
                          "u.name as user_name, d.id as driver_id " +
                          "FROM rides r " +
                          "JOIN users u ON r.user_id = u.id " +
                          "LEFT JOIN drivers d ON r.driver_id = d.id " +
                          "ORDER BY r.created_at DESC LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String driverName = rs.getObject("driver_id") != null ? "Driver " + rs.getInt("driver_id") : "";
                Ride ride = new Ride(
                    rs.getInt("id"),
                    0,
                    rs.getInt("driver_id"),
                    rs.getString("user_name"),
                    driverName,
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    "",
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
        loadStatistics();
        loadRecentRides();
    }
    
    @FXML
    private void showUsers() {
        setActiveButton(usersBtn);
        showPanel(usersPanel);
        loadUsers();
    }
    
    @FXML
    private void showDrivers() {
        setActiveButton(driversBtn);
        showPanel(driversPanel);
        loadDrivers();
    }
    
    @FXML
    private void showRides() {
        setActiveButton(ridesBtn);
        showPanel(ridesPanel);
        loadAllRides();
    }
    
    private void showPanel(VBox panelToShow) {
        dashboardPanel.setVisible(false);
        dashboardPanel.setManaged(false);
        usersPanel.setVisible(false);
        usersPanel.setManaged(false);
        driversPanel.setVisible(false);
        driversPanel.setManaged(false);
        ridesPanel.setVisible(false);
        ridesPanel.setManaged(false);
        
        panelToShow.setVisible(true);
        panelToShow.setManaged(true);
    }
    
    private void loadUsers() {
    usersList.clear();
    try {
        Connection conn = DatabaseConnection.getConnection();
        // Only get users with type 'user' (not admin or driver)
        String query = "SELECT * FROM users WHERE user_type = 'user' ORDER BY created_at DESC";
        PreparedStatement stmt = conn.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            User user = new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone") != null ? rs.getString("phone") : "",
                rs.getString("user_type"),
                rs.getString("created_at"),
                true  // flag for constructor with phone
            );
            usersList.add(user);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    
    private void loadDrivers() {
        driversList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT d.id, d.name, d.email, d.license_number, d.vehicle_number, d.vehicle_type, " +
                         "CASE WHEN d.is_online = 1 THEN 'Online' ELSE 'Offline' END as status, " +
                         "d.total_rides " +
                         "FROM drivers d " +
                         "ORDER BY d.id DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Driver driver = new Driver(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("status"),
                    rs.getInt("total_rides"),
                    rs.getString("license_number"),
                    rs.getString("vehicle_number"),
                    rs.getString("vehicle_type")
                );
                driversList.add(driver);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadAllRides() {
        allRidesList.clear();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String filter = ridesFilterCombo.getValue();
            
            String query = "SELECT r.*, u.name as user_name, d.name as driver_name " +
                         "FROM rides r " +
                         "JOIN users u ON r.user_id = u.id " +
                         "LEFT JOIN drivers dr ON r.driver_id = dr.id " +
                         "LEFT JOIN users d ON dr.user_id = d.id";
            
            if (filter != null && !filter.equals("All")) {
                query += " WHERE r.status = ?";
            }
            
            query += " ORDER BY r.pickup_time DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            if (filter != null && !filter.equals("All")) {
                stmt.setString(1, filter.toLowerCase());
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
                    rs.getInt("user_id"),
                    driverId,
                    rs.getString("user_name"),
                    driverName,
                    rs.getString("pickup_location"),
                    rs.getString("dropoff_location"),
                    pickupTime,
                    rs.getString("status"),
                    rs.getDouble("fare")
                );
                allRidesList.add(ride);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setActiveButton(Button activeBtn) {
        dashboardBtn.getStyleClass().remove("nav-btn-active");
        usersBtn.getStyleClass().remove("nav-btn-active");
        driversBtn.getStyleClass().remove("nav-btn-active");
        ridesBtn.getStyleClass().remove("nav-btn-active");
        activeBtn.getStyleClass().add("nav-btn-active");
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
