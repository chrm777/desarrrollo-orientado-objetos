module cl.locopepe.locopepe {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.locopepe.locopepe to javafx.fxml;
    exports cl.locopepe.locopepe;
    exports cl.locopepe.locopepe.model;
    opens cl.locopepe.locopepe.model to javafx.fxml;
    exports cl.locopepe.locopepe.controlador;
    opens cl.locopepe.locopepe.controlador to javafx.fxml;
}