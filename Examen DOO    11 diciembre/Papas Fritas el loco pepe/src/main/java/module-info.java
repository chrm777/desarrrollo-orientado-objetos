module com.example.papasfritasellocopepe {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.papasfritasellocopepe to javafx.fxml;
    exports com.example.papasfritasellocopepe;
}