package cl.autofix.controller;

import cl.autofix.model.Auto;
import cl.autofix.model.Furgon;
import cl.autofix.model.Vehiculo;
import cl.autofix.repository.VehiculoRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * CONTROLLER — Coordina la ventana: lee el formulario, pide al modelo que cree
 * el vehículo y al repository que lo guarde, y muestra el resultado.
 * No contiene SQL ni datos de conexión.
 */
public class MainController {

    private static final String SELECCIONE = "Seleccione";

    // EP3: acceso a datos (el repository usa AutoDao y FurgonDao, sin JOIN)
    private final VehiculoRepository repository = new VehiculoRepository();

    // ---------- Formulario ----------
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private TextField txtModelo;
    @FXML private CheckBox chkGarantiaVigente;
    @FXML private CheckBox chkGarantiaActiva;
    @FXML private TextField txtCapacidad;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    // ---------- Tabla ----------
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, Integer> colKilometraje;
    @FXML private TableColumn<Vehiculo, String> colCosto;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    // ---------- Mensajes ----------
    @FXML private Label lblMensaje;

    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();
    private Vehiculo enEdicion; // null = modo registro

    private static final DecimalFormat FORMATO_PESOS;
    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(new Locale("es", "CL"));
        simbolos.setGroupingSeparator('.');
        FORMATO_PESOS = new DecimalFormat("$#,##0", simbolos);
    }

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(SELECCIONE, Auto.TIPO, Furgon.TIPO);
        cbTipo.getSelectionModel().selectFirst();
        cbTipo.valueProperty().addListener((obs, antes, ahora) -> actualizarCamposSegunTipo());

        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getMarca()));
        colAnio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAnioFabricacion()));
        colKilometraje.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getKilometraje()));
        colCosto.setCellValueFactory(c -> new ReadOnlyStringWrapper(pesos(c.getValue().calcularCosto())));
        tabla.setItems(datos);
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        modoRegistro();

        // Carga inicial de ambas tablas (si están vacías, la tabla parte vacía y sin error)
        try {
            repository.cargar();
            datos.setAll(repository.listar());
            mostrarInfo("Datos cargados: " + datos.size() + " vehículo(s).");
        } catch (SQLException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // ======================== Acciones ========================

    @FXML
    private void onGuardar() {
        Vehiculo v;
        try {
            v = construirDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        boolean esNuevo = (enEdicion == null);
        try {
            if (esNuevo) {
                repository.agregar(v);                 // 1º se guarda en la BD...
            } else {
                repository.actualizar(enEdicion, v);
            }
        } catch (SQLException e) {
            mostrarError((esNuevo ? "Error al registrar: " : "Error al actualizar: ") + e.getMessage());
            return;
        }

        datos.setAll(repository.listar());             // ...2º se muestra en la tabla
        modoRegistro();
        mostrarExito(v.getMarca() + " (" + v.getTipo() + ") "
                + (esNuevo ? "registrado" : "actualizado") + " correctamente.");
    }

    @FXML
    private void onCancelar() {
        modoRegistro();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEditar() {
        Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = sel;
        cbTipo.setValue(sel.getTipo());
        cbTipo.setDisable(true); // el tipo no cambia al editar
        txtMarca.setText(sel.getMarca());
        txtAnio.setText(String.valueOf(sel.getAnioFabricacion()));
        txtKilometraje.setText(String.valueOf(sel.getKilometraje()));
        if (sel instanceof Auto a) {
            txtModelo.setText(a.getModelo());
            chkGarantiaVigente.setSelected(a.isGarantiaVigente());
            chkGarantiaActiva.setSelected(a.isGarantiaActiva());
        } else if (sel instanceof Furgon f) {
            txtCapacidad.setText(String.valueOf(f.getCapacidadToneladas()));
        }
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        mostrarInfo("Editando " + sel.getMarca() + " (" + sel.getTipo()
                + "). Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione un vehículo de la tabla para eliminar.");
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + sel.getMarca() + " (" + sel.getTipo() + ")?", ButtonType.YES, ButtonType.NO);
        confirmar.setHeaderText(null);
        confirmar.setTitle("Confirmar eliminación");
        if (confirmar.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            repository.eliminar(sel);
            datos.remove(sel);
            mostrarExito(sel.getMarca() + " (" + sel.getTipo() + ") eliminado correctamente.");
        } catch (SQLException e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }

    // ======================== Apoyo ========================

    private Vehiculo construirDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null || SELECCIONE.equals(tipo)) {
            throw new IllegalArgumentException("Seleccione el tipo de vehículo.");
        }
        String marca = txtMarca.getText();
        int anio = leerEntero(txtAnio, "Año");
        int kilometraje = leerEntero(txtKilometraje, "Kilometraje");
        int id = (enEdicion == null) ? 0 : enEdicion.getId();

        if (Auto.TIPO.equals(tipo)) {
            return new Auto(id, marca, anio, kilometraje,
                    txtModelo.getText(), chkGarantiaVigente.isSelected(), chkGarantiaActiva.isSelected());
        }
        return new Furgon(id, marca, anio, kilometraje, leerDecimal(txtCapacidad, "Capacidad"));
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    // Acepta "1.5" o "1,5"
    private double leerDecimal(TextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número.");
        }
    }

    private void modoRegistro() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.getSelectionModel().selectFirst();
        txtMarca.clear();
        txtAnio.clear();
        txtKilometraje.clear();
        txtModelo.clear();
        chkGarantiaVigente.setSelected(false);
        chkGarantiaActiva.setSelected(false);
        txtCapacidad.clear();
        btnGuardar.setText("Registrar");
        btnCancelar.setDisable(true);
        btnEditar.setDisable(false);
        btnEliminar.setDisable(false);
        actualizarCamposSegunTipo();
    }

    private void actualizarCamposSegunTipo() {
        boolean esAuto = Auto.TIPO.equals(cbTipo.getValue());
        boolean esFurgon = Furgon.TIPO.equals(cbTipo.getValue());
        txtModelo.setDisable(!esAuto);
        chkGarantiaVigente.setDisable(!esAuto);
        chkGarantiaActiva.setDisable(!esAuto);
        txtCapacidad.setDisable(!esFurgon);
    }

    private void mostrarInfo(String texto) {
        mostrar(texto, "mensaje-info");
    }

    private void mostrarExito(String texto) {
        mostrar(texto, "mensaje-exito");
    }

    private void mostrarError(String texto) {
        mostrar(texto, "mensaje-error");
    }

    private void mostrar(String texto, String estilo) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-info", "mensaje-exito", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
    }

    private static String pesos(int monto) {
        return FORMATO_PESOS.format(monto);
    }
}
