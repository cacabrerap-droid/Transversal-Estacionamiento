package cl.duoc.estacionamiento.controller;

import cl.duoc.estacionamiento.dao.*;
import cl.duoc.estacionamiento.model.*;
import cl.duoc.estacionamiento.repository.VehiculoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class MainController {
    private final VehiculoRepository repository = new VehiculoRepository(new VehiculoDaoMySQL());
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar, txtCodigo, txtPatente, txtPuertas, txtCilindrada;
    @FXML private ComboBox<String> cbTipo;
    @FXML private HBox boxPuertas, boxCilindrada;
    @FXML private Button btnEliminar;
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colCodigo, colPatente, colTipo, colResultado;
    @FXML private Label lblMensaje;

    private Vehiculo enEdicion;
    private boolean porConfirmar;

    @FXML
    private void initialize() {
        cbTipo.getItems().addAll(Automovil.TIPO, Motocicleta.TIPO);
        cbTipo.valueProperty().addListener((o, a, b) -> mostrarCampos());
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultado()));
        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, v) -> {
            if (v != null) {
                cargarFormulario(v);
            }
        });
        txtBuscar.textProperty().addListener((o, a, b) -> filtrar());
        limpiar();
        try {
            repository.cargar();
            filtrar();
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Vehiculo v = crear();
            if (enEdicion != null) {
                v.setId(enEdicion.getId());
            }
            repository.guardar(v);
            limpiar();
            filtrar();
            lblMensaje.setText("Vehículo " + v.getPatente() + " guardado.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (enEdicion == null) {
            lblMensaje.setText("Selecciona un vehículo.");
        } else if (!porConfirmar) {
            porConfirmar = true;
            btnEliminar.setText("Confirmar");
            lblMensaje.setText("¿Eliminar " + enEdicion.getPatente() + "? Presiona Confirmar o Cancelar.");
        } else {
            try {
                repository.eliminar(enEdicion.getId());
                limpiar();
                filtrar();
                lblMensaje.setText("Vehículo eliminado.");
            } catch (PersistenciaException e) {
                lblMensaje.setText(e.getMessage());
            }
        }
    }

    @FXML
    private void limpiar() {
        enEdicion = null;
        tabla.getSelectionModel().clearSelection();
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        for (TextField campo : new TextField[]{txtCodigo, txtPatente, txtPuertas, txtCilindrada}) {
            campo.clear();
        }
        reiniciarConfirmacion();
        lblMensaje.setText("");
    }

    private void cargarFormulario(Vehiculo v) {
        reiniciarConfirmacion();
        lblMensaje.setText("");
        enEdicion = v;
        cbTipo.setValue(v.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(v.getCodigo());
        txtPatente.setText(v.getPatente());
        if (v instanceof Automovil a) {
            txtPuertas.setText(String.valueOf(a.getPuertas()));
        } else if (v instanceof Motocicleta m) {
            txtCilindrada.setText(String.valueOf(m.getCilindradaCc()));
        }
    }

    private Vehiculo crear() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        if (tipo.equals(Automovil.TIPO)) {
            return new Automovil(txtCodigo.getText(), txtPatente.getText(), entero(txtPuertas, "Puertas"));
        }
        return new Motocicleta(txtCodigo.getText(), txtPatente.getText(), entero(txtCilindrada, "Cilindrada"));
    }

    private int entero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un número entero.");
        }
    }

    private void mostrarCampos() {
        ver(boxPuertas, Automovil.TIPO.equals(cbTipo.getValue()));
        ver(boxCilindrada, Motocicleta.TIPO.equals(cbTipo.getValue()));
    }

    private void ver(HBox caja, boolean visible) {
        caja.setVisible(visible);
        caja.setManaged(visible);
    }

    private void filtrar() {
        datos.setAll(repository.buscar(txtBuscar.getText()));
    }

    private void reiniciarConfirmacion() {
        porConfirmar = false;
        btnEliminar.setText("Eliminar");
    }
}
