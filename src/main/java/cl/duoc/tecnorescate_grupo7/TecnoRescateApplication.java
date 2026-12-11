package cl.duoc.tecnorescate_grupo7;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TecnoRescateApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(TecnoRescateApplication.class.getResource("TecnoRescateVista.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 720);
        stage.setTitle("TecnoRescate - Gestión de Solicitudes");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}