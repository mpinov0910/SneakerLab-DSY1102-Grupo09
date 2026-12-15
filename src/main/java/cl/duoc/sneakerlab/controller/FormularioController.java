package cl.duoc.sneakerlab.controller;

import cl.duoc.sneakerlab.model.*;
import cl.duoc.sneakerlab.repository.SneakerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;

public class FormularioController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private Spinner<Integer> spnTalla;
    @FXML private ComboBox<String> cmbColor;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private RadioButton rbLimpieza;
    @FXML private RadioButton rbRestauracion;
    @FXML private ToggleGroup grupoTipo;

    @FXML private VBox boxLimpieza;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbSuciedad;

    @FXML private VBox boxRestauracion;
    @FXML private ComboBox<String> cmbTipoTrabajo;
    @FXML private Spinner<Integer> spnInsumos;

    private SneakerRepository repository;
    private Calzado calzadoActual;

    @FXML
    public void initialize() {
        spnTalla.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(34, 48, 40));
        spnInsumos.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 1));

        cmbColor.setItems(FXCollections.observableArrayList(Calzado.COLORES_VALIDOS));
        cmbEstado.setItems(FXCollections.observableArrayList(Calzado.ESTADOS_VALIDOS));
        cmbMaterial.setItems(FXCollections.observableArrayList(LimpiezaProfunda.MATERIALES_VALIDOS));
        cmbSuciedad.setItems(FXCollections.observableArrayList(LimpiezaProfunda.NIVELES_VALIDOS));
        cmbTipoTrabajo.setItems(FXCollections.observableArrayList(Restauracion.TRABAJOS_VALIDOS));

        grupoTipo.selectedToggleProperty().addListener((obs, oldT, newT) -> actualizarCamposPorTipo());

        txtRut.focusedProperty().addListener((obs, oldF, newF) -> {
            if (!newF && !txtRut.getText().trim().isEmpty()) {
                buscarClienteExistente();
            }
        });
    }

    public void inicializarDatos(SneakerRepository repository, Calzado calzadoEditar) {
        this.repository = repository;
        this.calzadoActual = calzadoEditar;

        if (calzadoEditar == null) {
            cmbEstado.setValue("Recibido");
            cmbEstado.setDisable(true);
            rbLimpieza.setSelected(true);
            actualizarCamposPorTipo();
        } else {
            txtCodigo.setText(calzadoEditar.getCodigoOrden());
            txtCodigo.setDisable(true);

            txtRut.setText(calzadoEditar.getCliente().getRut());
            txtNombre.setText(calzadoEditar.getCliente().getNombreCompleto());
            txtTelefono.setText(calzadoEditar.getCliente().getTelefono());

            txtMarca.setText(calzadoEditar.getMarca());
            txtModelo.setText(calzadoEditar.getModelo());
            spnTalla.getValueFactory().setValue(calzadoEditar.getTalla());
            cmbColor.setValue(calzadoEditar.getColor());
            cmbEstado.setValue(calzadoEditar.getEstado());
            cmbEstado.setDisable(false);

            if (calzadoEditar instanceof LimpiezaProfunda lp) {
                rbLimpieza.setSelected(true);
                cmbMaterial.setValue(lp.getMaterial());
                cmbSuciedad.setValue(lp.getNivelSuciedad());
            } else if (calzadoEditar instanceof Restauracion r) {
                rbRestauracion.setSelected(true);
                cmbTipoTrabajo.setValue(r.getTipoTrabajo());
                spnInsumos.getValueFactory().setValue(r.getCantidadInsumos());
            }
            actualizarCamposPorTipo();
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esLimpieza = rbLimpieza.isSelected();
        boxLimpieza.setDisable(!esLimpieza);
        boxRestauracion.setDisable(esLimpieza);
    }

    private void buscarClienteExistente() {
        try {
            Cliente c = repository.buscarClientePorRut(txtRut.getText());
            if (c != null) {
                txtNombre.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getTelefono());
            }
        } catch (SQLException | NegocioException ignored) {}
    }

    @FXML
    private void handleGuardar() {
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            String codigo = txtCodigo.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int talla = spnTalla.getValue();
            String color = cmbColor.getValue();
            String estado = cmbEstado.getValue();

            Calzado objetoCalzado;
            if (rbLimpieza.isSelected()) {
                objetoCalzado = new LimpiezaProfunda(
                        codigo, cliente, marca, modelo, talla, color, estado,
                        cmbMaterial.getValue(), cmbSuciedad.getValue()
                );
            } else {
                objetoCalzado = new Restauracion(
                        codigo, cliente, marca, modelo, talla, color, estado,
                        cmbTipoTrabajo.getValue(), spnInsumos.getValue()
                );
            }

            if (calzadoActual == null) {
                repository.registrarCalzado(objetoCalzado);
            } else {
                repository.actualizarCalzado(objetoCalzado);
            }

            cerrarVentana();

        } catch (NegocioException e) {
            mostrarError("Error de Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de Base de Datos", "No se pudo guardar en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}