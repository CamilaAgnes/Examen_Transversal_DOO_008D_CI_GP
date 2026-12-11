module cl.duoc.tecnorescate_grupo7 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.tecnorescate_grupo7 to javafx.fxml;
    opens cl.duoc.tecnorescate_grupo7.controller to javafx.fxml;
    opens cl.duoc.tecnorescate_grupo7.model to javafx.base;

    exports cl.duoc.tecnorescate_grupo7;
    exports cl.duoc.tecnorescate_grupo7.controller;
}