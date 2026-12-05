module com.anny {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.anny to javafx.fxml;
    exports com.anny;
}
