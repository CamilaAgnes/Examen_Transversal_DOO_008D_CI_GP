module cl.duoc.tecnorescate {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.tecnorescate_grupo7.controller to javafx.fxml;
    opens cl.duoc.tecnorescate_grupo7.model to javafx.base;
    exports cl.duoc.tecnorescate_grupo7;
}