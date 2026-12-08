module com.anny {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;

    exports com.anny;
    opens com.anny to javafx.fxml;
    opens com.anny.controller to javafx.fxml;
}