package cl.duoc.sneakerlab.controller;

import cl.duoc.sneakerlab.App;
import cl.duoc.sneakerlab.dao.CalzadoDAOImpl;
import cl.duoc.sneakerlab.model.Calzado;
import cl.duoc.sneakerlab.model.NegocioException;
import cl.duoc.sneakerlab.repository.SneakerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Calzado> tblCalzados;
    @FXML private TableColumn<Calzado, String> colCodigo;
    @FXML private TableColumn<Calzado, String> colTipo;
    @FXML private TableColumn<Calzado, String> colCliente;
    @FXML private TableColumn<Calzado, String> colDetalle;
    @FXML private TableColumn<Calzado, String> colEstado;
    @FXML private TableColumn<Calzado, String> colValor;

    private SneakerRepository repository;
    private FilteredList<Calzado> listaFiltrada;

    @FXML
    public void initialize() {
        repository = new SneakerRepository(new CalzadoDAOImpl());

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Limpieza Profunda", "Restauración"));
        cmbFiltroTipo.setValue("Todos");

        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoServicio()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClienteInfo()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo() + " (T" + data.getValue().getTalla() + ")"));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCostoFormateado()));

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            ObservableList<Calzado> datos = repository.obtenerTodos();
            listaFiltrada = new FilteredList<>(datos, p -> true);
            tblCalzados.setItems(listaFiltrada);

            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
            cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        } catch (SQLException | NegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los registros: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(calzado -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado)
                    || calzado.getTipoServicio().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || calzado.getCodigoOrden().toLowerCase().contains(texto)
                    || calzado.getCliente().getRut().toLowerCase().contains(texto)
                    || calzado.getCliente().getNombreCompleto().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    @FXML
    private void handleNuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarPedido() {
        Calzado seleccionado = tblCalzados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un registro de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminarPedido() {
        Calzado seleccionado = tblCalzados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un registro de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar la orden " + seleccionado.getCodigoOrden() + "?");
        confirm.setContentText("Esta acción eliminará el registro de la base de datos y recalculará descuentos R4.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarCalzado(seleccionado);
                tblCalzados.refresh();
            } catch (SQLException | NegocioException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerGarantia() {
        Calzado seleccionado = tblCalzados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un calzado para generar su ticket de garantía.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Ticket de Garantía", seleccionado.generarTicketGarantia());
    }

    private void abrirFormulario(Calzado calzadoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/FormularioView.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, calzadoEditar);

            Stage stage = new Stage();
            stage.setTitle(calzadoEditar == null ? "Registrar Nuevo Calzado - SneakerLab" : "Editar Orden " + calzadoEditar.getCodigoOrden());
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();

            tblCalzados.refresh();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}