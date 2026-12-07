package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import dev.jd06p.caso_pixelvault.model.Jugador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;
import dev.jd06p.caso_pixelvault.model.PaseDigital;
import dev.jd06p.caso_pixelvault.model.PrestamoFisico;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;

public class PrestamoController {

    private static final String TIPO_FISICO = "Préstamo Físico";
    private static final String TIPO_DIGITAL = "Pase Digital";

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
    private void initialize() {
        cmbTipoPrestamo.getItems().addAll(TIPO_FISICO, TIPO_DIGITAL);
        cmbPlataforma.getItems().addAll("PS5", "XBOX_SERIES", "NINTENDO_SWITCH", "PC");
        cmbClasificacionEdad.getItems().addAll("TODOS", "MAYORES_13", "MAYORES_18");
        cmbEstadoDisco.getItems().addAll("SELLADO", "COMO_NUEVO", "USADO");
        cmbRegion.getItems().addAll("CHILE", "USA", "EUROPA");
        cmbMembresia.getItems().addAll("BRONCE", "PLATA", "ORO");
        txtCodigo.setText("JUE-0001");
        txtEstado.setText("RESERVADO");

        cmbTipoPrestamo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        grupoJugador.selectedToggleProperty().addListener((obs, anterior, actual) -> actualizarCamposJugador());

        configurarComboJugador();
        cargarJugadores();
        actualizarCamposPorTipo();
        actualizarCamposJugador();
    }


    @FXML
    private void onRegistrar() {
        Jugador jugador;
        PrestamoVideojuego prestamo;
        try {
            jugador = obtenerJugador();
            prestamo = crearPrestamoVideojuego(jugador);
        } catch (NumberFormatException e) {
            mostrarError("La tarifa base, los días de arriendo y las horas de acceso deben ser números enteros válidos");
            return;
        }catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        if (rbNuevo.isSelected()) {
            cmbJugador.getItems().add(jugador);
        }
        mostrarExito("Préstamo registrado correctamente.\n\n" + prestamo.emitirTicketDigital());
    }

    @FXML
    private void onCancelar() {
        Navegador.navegar("main-view.fxml", "Controlador de Prestamos de Videojuegos");
    }

    private void configurarComboJugador() {
        cmbJugador.setConverter(new StringConverter<>() {
            @Override
            public String toString(Jugador jugador) {
                return jugador == null ? "" : describir(jugador);
            }

            @Override
            public Jugador fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarJugadores() {
        cmbJugador.getItems().addAll(
                new Jugador("12345678-5", "ShadowHunter", "shadow@pixelvault.cl", "ORO"),
                new Jugador("98765432-1", "PixelQueen", "queen@pixelvault.cl", "PLATA")
        );
    }

    private Jugador obtenerJugador() {
        if (rbExistente.isSelected()) {
            Jugador seleccionado = cmbJugador.getValue();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Debes seleccionar un jugador existente.");
            }
            return seleccionado;
        }
        return crearDesdeFormulario();
    }

    private PrestamoVideojuego crearPrestamoVideojuego(Jugador jugador) {
        String tipo = cmbTipoPrestamo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar un tipo de préstamo:");
        }
        String codigo = leerTexto(txtCodigo);
        String titulo = leerTexto(txtVideojuego);
        String plataforma = cmbPlataforma.getValue();
        String clasificacion = cmbClasificacionEdad.getValue();
        int tarifaBase = Integer.parseInt(leerTexto(txtTarifaBase));

        if (TIPO_FISICO.equals(tipo)) {
            String estadoDisco = cmbEstadoDisco.getValue();
            int diasArriendo = Integer.parseInt(leerTexto(txtDias));
            return new PrestamoFisico(
                    codigo, titulo, plataforma, clasificacion,
                    tarifaBase, jugador, estadoDisco, diasArriendo
            );
        }
        String region = cmbRegion.getValue();
        int horasAcceso = Integer.parseInt(leerTexto(txtHorasAcceso));
        return new PaseDigital(
                codigo, titulo, plataforma, clasificacion,
                tarifaBase, jugador, region, horasAcceso
        );
    }

    private Jugador crearDesdeFormulario() {
        String rut = leerTexto(txtRut);
        String nickname = leerTexto(txtNickname);
        String correo = leerTexto(txtCorreo);
        return new Jugador(rut, nickname, correo, cmbMembresia.getValue());
    }

    private String leerTexto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private void actualizarCamposPorTipo() {
        boolean esFisico = TIPO_FISICO.equals(cmbTipoPrestamo.getValue());
        boolean esDigital = TIPO_DIGITAL.equals(cmbTipoPrestamo.getValue());
        paneFisico.setDisable(!esFisico);
        paneDigital.setDisable(!esDigital);
    }

    private void actualizarCamposJugador() {
        boolean esExistente = rbExistente.isSelected();
        cmbJugador.setDisable(!esExistente);
        txtRut.setDisable(esExistente);
        txtNickname.setDisable(esExistente);
        txtCorreo.setDisable(esExistente);
        cmbMembresia.setDisable(esExistente);

        if (esExistente) {
            txtRut.clear();
            txtNickname.clear();
            txtCorreo.clear();
            cmbMembresia.setValue(null);
        } else {
            cmbJugador.setValue(null);
        }
    }

    private String describir(Jugador jugador) {
        return jugador.getNickname() + " (" + jugador.getRut() + ")";
    }

    private void mostrarExito(String mensaje) {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Operación exitosa", mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}