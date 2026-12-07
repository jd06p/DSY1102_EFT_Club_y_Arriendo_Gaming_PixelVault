package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import dev.jd06p.caso_pixelvault.model.Jugador;
import dev.jd06p.caso_pixelvault.model.PaseDigital;
import dev.jd06p.caso_pixelvault.model.PrestamoFisico;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MainController {
    @FXML
    private Label welcomeText;

    @FXML
    private TextField txtBuscar;

    @FXML TableView<PrestamoVideojuego> tablaPrestamos;

    @FXML
    private TableColumn<PrestamoVideojuego, String> colCodigo;

    @FXML
    private TableColumn<PrestamoVideojuego, String> colTitulo;

    @FXML
    private TableColumn<PrestamoVideojuego, String> colTipo;

    @FXML
    private TableColumn<PrestamoVideojuego, String> colJugador;

    @FXML
    private TableColumn<PrestamoVideojuego, String> colEstado;

    @FXML
    private TableColumn<PrestamoVideojuego, Integer> colCosto;

    private final ObservableList<PrestamoVideojuego> listaPrestamos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCodigo()));

        colTitulo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTituloJuego()));

        colTipo.setCellValueFactory(cellData -> {
            String tipo = (cellData.getValue() instanceof PrestamoFisico)
                    ? "Prestamo Físico"
                    : "Pase Digital";
            return new SimpleStringProperty(tipo);
        });

        colJugador.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getJugador().getNickname()));

        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEstado()));

        colCosto.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().calcularCostoTotal()));

        cargarDatosPrueba();
    }

    private void cargarDatosPrueba() {
        Jugador j1 = new Jugador("12345678-5", "ShadowHunter", "shadow@pixelvault.cl", "ORO");
        Jugador j2 = new Jugador("98765432-1", "PixelQueen", "queen@pixelvault.cl", "PLATA");

        PrestamoVideojuego p1 = new PrestamoFisico(
                "JUE-0001", "God of War Ragnarök", "PS5", "MAYORES_18",
                10000, j1, "SELLADO", 3
        );

        PrestamoVideojuego p2 = new PaseDigital(
                "JUE-0002", "Halo Infinite", "XBOX_SERIES", "MAYORES_13",
                8000, j2, "USA", 24
        );

        listaPrestamos.addAll(p1, p2);
        tablaPrestamos.setItems(listaPrestamos);
    }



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
