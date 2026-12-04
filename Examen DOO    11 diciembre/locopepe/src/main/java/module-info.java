module cl.locopepe.locopepe {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.locopepe.locopepe to javafx.fxml;
    exports cl.locopepe.locopepe;
    exports cl.locopepe.locopepe.conexion.controller;
    opens cl.locopepe.locopepe.conexion.controller to javafx.fxml;
    exports cl.locopepe.locopepe.conexion.controller.model;
    opens cl.locopepe.locopepe.conexion.controller.model to javafx.fxml;
    exports cl.locopepe.locopepe.conexion.controller.controlador;
    opens cl.locopepe.locopepe.conexion.controller.controlador to javafx.fxml;
}