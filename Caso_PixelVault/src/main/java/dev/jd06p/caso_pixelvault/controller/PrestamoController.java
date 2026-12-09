package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import dev.jd06p.caso_pixelvault.dao.PersistenciaException;
import dev.jd06p.caso_pixelvault.model.Jugador;
import dev.jd06p.caso_pixelvault.repository.JugadorRepository;
import dev.jd06p.caso_pixelvault.repository.PrestamoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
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
    private static final String CODIGO_VALIDACION = "JUE-0000";
    @FXML private Label lblTituloFormulario;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoPrestamo;
    @FXML private TextField txtVideojuego;
    @FXML private ComboBox<String> cmbPlataforma;
    @FXML private ComboBox<String> cmbClasificacionEdad;
    @FXML private TextField txtTarifaBase;
    @FXML private ComboBox<String> cmbEstado;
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

    private final PrestamoRepository prestamoRepository = new PrestamoRepository();
    private final JugadorRepository jugadorRepository = new JugadorRepository();
    private PrestamoVideojuego prestamoEnEdicion;


    @FXML
    private void initialize() {
        cmbTipoPrestamo.getItems().addAll(TIPO_FISICO, TIPO_DIGITAL);
        cmbPlataforma.getItems().addAll("PS5", "XBOX_SERIES", "NINTENDO_SWITCH", "PC");
        cmbClasificacionEdad.getItems().addAll("TODOS", "MAYORES_13", "MAYORES_18");
        cmbEstadoDisco.getItems().addAll("SELLADO", "COMO_NUEVO", "USADO");
        cmbRegion.getItems().addAll("CHILE", "USA", "EUROPA");
        cmbMembresia.getItems().addAll("BRONCE", "PLATA", "ORO");
        txtCodigo.setPromptText("Se genera al registrar");
        cmbEstado.getItems().addAll("RESERVADO", "EN_USO", "FINALIZADO");
        cmbEstado.setValue("RESERVADO");
        cmbEstado.setDisable(true);

        rbExistente.setSelected(true);

        cmbTipoPrestamo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        grupoJugador.selectedToggleProperty().addListener((obs, anterior, actual) -> actualizarCamposJugador());
        cmbJugador.valueProperty().addListener((obs, anterior, actual) -> mostrarDatosJugadorSeleccionado(actual));

        configurarComboJugador();
        cargarJugadores();
        actualizarCamposPorTipo();
        actualizarCamposJugador();
    }


    @FXML
    private void onRegistrar() {
        try {
            Jugador jugador = obtenerJugador();

            if (prestamoEnEdicion != null) {
                PrestamoVideojuego prestamo = crearPrestamoVideojuego(jugador, prestamoEnEdicion.getCodigo());
                prestamo.setEstado(cmbEstado.getValue());
                boolean actualizado = prestamoRepository.actualizar(prestamo);
                if (actualizado) {
                    mostrarExito("Préstamo actualizado correctamente en Oracle.\n\n" + prestamo.emitirTicketDigital());
                    Navegador.navegar("main-view.fxml", "Controlador de Prestamos de Videojuegos");
                } else {
                    mostrarError("No se encontró el préstamo en la base de datos para actualizar.");
                }
                return;
            }

            crearPrestamoVideojuego(jugador, CODIGO_VALIDACION);
            String codigo = prestamoRepository.generarCodigo();
            PrestamoVideojuego prestamo = crearPrestamoVideojuego(jugador, codigo);
            txtCodigo.setText(codigo);

            if (rbNuevo.isSelected()) {
                prestamoRepository.insertarConJugadorNuevo(prestamo);
                mostrarExito("Jugador y préstamo registrados correctamente en Oracle.\n\n" + prestamo.emitirTicketDigital());
            } else {
                prestamoRepository.insertar(prestamo);
                mostrarExito("Préstamo registrado correctamente en Oracle.\n\n" + prestamo.emitirTicketDigital());
            }
            Navegador.navegar("main-view.fxml", "Controlador de Prestamos de Videojuegos");
        } catch (NumberFormatException e) {
            mostrarError("La tarifa base, los días de arriendo y las horas de acceso deben ser números enteros válidos.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el préstamo en Oracle:\n" + e.getMessage());
        }
    }

    public void cargarPrestamoParaEditar(PrestamoVideojuego prestamo) {
        this.prestamoEnEdicion = prestamo;

        lblTituloFormulario.setText("Edición de Préstamo (" + prestamo.getCodigo() + ")");
        btnRegistrar.setText("Guardar Cambios");

        txtCodigo.setText(prestamo.getCodigo());
        txtVideojuego.setText(prestamo.getTituloJuego());
        cmbPlataforma.setValue(prestamo.getPlataforma());
        cmbClasificacionEdad.setValue(prestamo.getClasificacionEdad());
        txtTarifaBase.setText(String.valueOf(prestamo.getTarifaBase()));

        cmbEstado.setValue(prestamo.getEstado());
        cmbEstado.setDisable(false);

        Jugador jugadorMatch = cmbJugador.getItems().stream()
                .filter(j -> j.getRut().equalsIgnoreCase(prestamo.getJugador().getRut()))
                .findFirst()
                .orElse(prestamo.getJugador());
        cmbJugador.setValue(jugadorMatch);

        if (prestamo instanceof PrestamoFisico fisico) {
            cmbTipoPrestamo.setValue(TIPO_FISICO);
            txtDias.setText(String.valueOf(fisico.getDiasArriendo()));
            cmbEstadoDisco.setValue(fisico.getEstadoDisco());
        } else if (prestamo instanceof PaseDigital digital) {
            cmbTipoPrestamo.setValue(TIPO_DIGITAL);
            cmbRegion.setValue(digital.getRegionCuenta());
            txtHorasAcceso.setText(String.valueOf(digital.getHorasAcceso()));
        }

        cmbTipoPrestamo.setDisable(true);
        rbNuevo.setDisable(true);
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
        try {
            cmbJugador.getItems().setAll(jugadorRepository.listarTodos());

        }catch (PersistenciaException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar jugadores",
                    "No se pudieron obtener los jugadores desde Oracle:\n" + e.getMessage());
        }
    }

    private void mostrarDatosJugadorSeleccionado(Jugador jugador) {
        if (jugador == null) {
            txtRut.clear();
            txtNickname.clear();
            txtCorreo.clear();
            cmbMembresia.setValue(null);
            return;
        }
        txtRut.setText(jugador.getRut());
        txtNickname.setText(jugador.getNickname());
        txtCorreo.setText(jugador.getCorreo());
        cmbMembresia.setValue(jugador.getNivelMembresia());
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

    private PrestamoVideojuego crearPrestamoVideojuego(Jugador jugador, String codigo) {
        String tipo = cmbTipoPrestamo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar un tipo de préstamo:");
        }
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