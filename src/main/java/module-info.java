module com.uber.ubermanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    
    opens com.uber.ubermanagement to javafx.fxml;
    opens com.uber.ubermanagement.controller to javafx.fxml;
    opens com.uber.ubermanagement.model to javafx.base;
    
    exports com.uber.ubermanagement;
    exports com.uber.ubermanagement.controller;
    exports com.uber.ubermanagement.model;
}
