package dev.jd06p.caso_pixelvault.controller;

import dev.jd06p.caso_pixelvault.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import dev.jd06p.caso_pixelvault.model.PrestamoFisico;
import dev.jd06p.caso_pixelvault.model.PrestamoVideojuego;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.ComboBox;
import dev.jd06p.caso_pixelvault.dao.PersistenciaException;
import dev.jd06p.caso_pixelvault.repository.PrestamoRepository;
import javafx.scene.control.Alert;
import javafx.scene.control.TableRow;
import java.util.List;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import java.util.Optional;

public class MainController {
    @FXML
    private Label welcomeText;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbFiltroEstado;

    @FXML
    private TableView<PrestamoVideojuego> tablaPrestamos;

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
    private final PrestamoRepository prestamoRepository = new PrestamoRepository();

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

        cmbFiltroEstado.getItems().addAll("TODOS", "RESERVADO", "EN_USO", "FINALIZADO");
        cmbFiltroEstado.setValue("TODOS");

        configurarEstilosFilas();
        configurarFiltros();
        cargarDatosDesdeRepositorio();
    }

    public void cargarDatosDesdeRepositorio() {
        try {
            List<PrestamoVideojuego> prestamos = prestamoRepository.listarTodos();
            listaPrestamos.setAll(prestamos);
        } catch (PersistenciaException | IllegalArgumentException e) {
            e.printStackTrace();
            String detalle = (e.getCause() != null) ? "\nDetalle: " + e.getCause().getMessage() : "";
            mostrarAlerta(Alert.AlertType.ERROR,
                    "Error al cargar préstamos",
                    "No se pudieron cargar los préstamos desde la base de datos:\n" + e.getMessage() + detalle);
        }
    }

    private void configurarEstilosFilas() {
        tablaPrestamos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(PrestamoVideojuego prestamo, boolean empty) {
                super.updateItem(prestamo, empty);
                getStyleClass().removeAll("fila-reservado", "fila-en-uso", "fila-finalizado");

                if (!empty && prestamo != null && prestamo.getEstado() != null) {
                    switch (prestamo.getEstado().toUpperCase()) {
                        case "RESERVADO" -> getStyleClass().add("fila-reservado");
                        case "EN_USO" -> getStyleClass().add("fila-en-uso");
                        case "FINALIZADO" -> getStyleClass().add("fila-finalizado");
                    }
                }
            }
        });
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void configurarFiltros() {
        FilteredList<PrestamoVideojuego> listaFiltrada = new FilteredList<>(listaPrestamos, p -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) ->
                aplicarFiltros(listaFiltrada));

        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) ->
                aplicarFiltros(listaFiltrada));

        SortedList<PrestamoVideojuego> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaPrestamos.comparatorProperty());

        tablaPrestamos.setItems(listaOrdenada);
    }

    private void aplicarFiltros(FilteredList<PrestamoVideojuego> listaFiltrada) {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(prestamo -> {
            boolean coincideTexto = texto.isEmpty()
                    || prestamo.getCodigo().toLowerCase().contains(texto)
                    || prestamo.getTituloJuego().toLowerCase().contains(texto)
                    || prestamo.getJugador().getNickname().toLowerCase().contains(texto)
                    || prestamo.getJugador().getRut().toLowerCase().contains(texto);


            boolean coincideEstado = (estadoSeleccionado == null || estadoSeleccionado.equals("TODOS"))
                    || prestamo.getEstado().equalsIgnoreCase(estadoSeleccionado);

            return coincideTexto && coincideEstado;
        });
    }



    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    protected void onAbout(){
        Navegador.navegar("about-view.fxml", "Acerca de");
    }

    @FXML
    protected void onIrPrestamo() {
        Navegador.navegar("prestamo-view.fxml", "Registro de Préstamo");
    }

    @FXML
    protected void onEditarPrestamo() {
        PrestamoVideojuego seleccionado = tablaPrestamos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Debes seleccionar un préstamo de la tabla para editar.");
            return;
        }

        PrestamoController controller = Navegador.navegar("prestamo-view.fxml", "Edición de Préstamo");
        if (controller != null) {
            controller.cargarPrestamoParaEditar(seleccionado);
        }
    }

    @FXML
    protected void onEliminarPrestamo() {
        PrestamoVideojuego seleccionado = tablaPrestamos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Debes seleccionar un préstamo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el préstamo " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Videojuego: " + seleccionado.getTituloJuego()
                + "\nJugador: " + seleccionado.getJugador().getNickname()
                + "\n\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = prestamoRepository.eliminar(seleccionado.getCodigo());
                if (eliminado) {
                    cargarDatosDesdeRepositorio();
                    mostrarAlerta(Alert.AlertType.INFORMATION,
                            "Préstamo eliminado",
                            "El préstamo " + seleccionado.getCodigo() + " fue eliminado correctamente.");
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING,
                            "No encontrado",
                            "No se encontró el préstamo en la base de datos.");
                }
            } catch (PersistenciaException | IllegalArgumentException e) {
                mostrarAlerta(Alert.AlertType.ERROR,
                        "Error al eliminar",
                        "No se pudo eliminar el préstamo:\n" + e.getMessage());
            }
        }
    }

    @FXML
    protected void onVerTicket() {
        PrestamoVideojuego seleccionado = tablaPrestamos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Debes seleccionar un préstamo de la tabla para ver su ticket.");
            return;
        }

        TextArea areaTicket = new TextArea(seleccionado.emitirTicketDigital());
        areaTicket.setEditable(false);
        areaTicket.setWrapText(true);
        areaTicket.setPrefRowCount(13);
        areaTicket.setPrefColumnCount(36);
        areaTicket.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 13px;");

        Alert dialogoTicket = new Alert(Alert.AlertType.INFORMATION);
        dialogoTicket.setTitle("Ticket Digital - " + seleccionado.getCodigo());
        dialogoTicket.setHeaderText("Comprobante de Arriendo PixelVault");
        dialogoTicket.getDialogPane().setContent(areaTicket);
        dialogoTicket.showAndWait();
    }


}
