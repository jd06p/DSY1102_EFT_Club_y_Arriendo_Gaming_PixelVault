package dev.jd06p.caso_pixelvault;

import dev.jd06p.caso_pixelvault.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Navegador.setStage(stage);
        stage.setMinHeight(600);
        stage.setMinWidth(800);

        MainController controlador = Navegador.navegar("main-view.fxml", "Controlador de Prestamos de Videojuegos");
        stage.show();
    }
}
