package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    protected void onAbout(){
        AboutController controller = Navegador.navegar("about-view.fxml","Acerca de");
    }

    @FXML
    protected void onIrPrestamo() {
        Navegador.navegar("prestamo-view.fxml", "Registro de Préstamo");
    }

}
