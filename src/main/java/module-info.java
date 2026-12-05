module cl.duoc.bosque_aureo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.bosque_aureo to javafx.fxml;
    opens cl.duoc.bosque_aureo.controller to javafx.fxml;
    exports cl.duoc.bosque_aureo;
}