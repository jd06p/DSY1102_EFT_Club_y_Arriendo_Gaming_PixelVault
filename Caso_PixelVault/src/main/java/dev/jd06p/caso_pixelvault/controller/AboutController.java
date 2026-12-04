package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import javafx.fxml.FXML;

public class AboutController {


    @FXML
    public void onBack(){
        Navegador.navegar("main-view.fxml","Controlador de Prestamos de Videojuegos");
    }
}
