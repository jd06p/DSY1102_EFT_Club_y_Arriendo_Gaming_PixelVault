package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import dev.jd06p.caso_pixelvault.model.Jugador;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PrestamoController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoPrestamo;
    @FXML private TextField txtVideojuego;
    @FXML private ComboBox<String> cmbPlataforma;
    @FXML private ComboBox<String> cmbClasificacionEdad;
    @FXML private TextField txtTarifaBase;
    @FXML private TextField txtEstado;

    @FXML private TitledPane paneFisico;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cmbEstadoDisco;

    @FXML private TitledPane paneDigital;
    @FXML private ComboBox<String> cmbRegion;
    @FXML private TextField txtHorasAcceso;

    @FXML private RadioButton rbExistente;
    @FXML private RadioButton rbNuevo;
    @FXML private ToggleGroup grupoJugador;
    @FXML private ComboBox<Jugador> cmbJugador;
    @FXML private TextField txtRut;
    @FXML private TextField txtNickname;
    @FXML private TextField txtCorreo;
    @FXML private ComboBox<String> cmbMembresia;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML
    public void initialize() {
        cmbTipoPrestamo.getItems().addAll("Préstamo Físico", "Pase Digital");
        cmbPlataforma.getItems().addAll("PS5", "XBOX_SERIES", "NINTENDO_SWITCH", "PC");
        cmbClasificacionEdad.getItems().addAll("TODOS", "MAYORES_13", "MAYORES_18");
        cmbEstadoDisco.getItems().addAll("SELLADO", "COMO_NUEVO", "USADO");
        cmbRegion.getItems().addAll("CHILE", "USA", "EUROPA");
        cmbMembresia.getItems().addAll("BRONCE", "PLATA", "ORO");

        cmbTipoPrestamo.valueProperty().addListener((obs, ant, nuevo) -> {
            paneFisico.setDisable(!"Préstamo Físico".equals(nuevo));
            paneDigital.setDisable(!"Pase Digital".equals(nuevo));
        });

        actualizarCamposJugador();
        grupoJugador.selectedToggleProperty().addListener((obs, ant, nuevo) -> actualizarCamposJugador());
    }

    private void actualizarCamposJugador() {
        boolean esExistente = rbExistente.isSelected();
        cmbJugador.setDisable(!esExistente);

        txtRut.setDisable(esExistente);
        txtNickname.setDisable(esExistente);
        txtCorreo.setDisable(esExistente);
        cmbMembresia.setDisable(esExistente);
    }

    @FXML
    private void registrarPrestamo(ActionEvent event) {
        try {
            Jugador jugadorSeleccionado;
            if (rbExistente.isSelected()) {
                jugadorSeleccionado = cmbJugador.getValue();
                if (jugadorSeleccionado == null) {
                    throw new IllegalArgumentException("Debes seleccionar un jugador existente.");
                }
            } else {
                jugadorSeleccionado = new Jugador(
                        txtRut.getText(),
                        txtNickname.getText(),
                        txtCorreo.getText(),
                        cmbMembresia.getValue()
                );
            }

            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro validado",
                    "Formulario listo para el jugador: " + jugadorSeleccionado.getNickname());

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        Navegador.navegar("main-view.fxml", "PixelVault");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}