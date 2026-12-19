module cl.duoc.estacionamiento {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.estacionamiento.controller to javafx.fxml;
    exports cl.duoc.estacionamiento to javafx.graphics;
}
