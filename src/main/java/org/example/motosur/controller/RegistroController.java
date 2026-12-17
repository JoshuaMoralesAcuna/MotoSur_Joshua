
package org.example.motosur.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.example.motosur.model.Auto;
import org.example.motosur.model.Camion;
import org.example.motosur.model.Motocicleta;
import org.example.motosur.model.Propietario;
import org.example.motosur.model.Vehiculo;
import org.example.motosur.repository.VehiculoRepository;

import java.sql.SQLException;
import java.time.Year;

// controlador del formulario de registro
public class RegistroController {

    @FXML private ComboBox<String> cmbTipo;

    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;

    @FXML private javafx.scene.layout.GridPane panelAuto;
    @FXML private javafx.scene.layout.GridPane panelMoto;
    @FXML private javafx.scene.layout.GridPane panelCamion;

    @FXML private TextField txtPuertas;
    @FXML private ComboBox<Auto.Combustible> cmbCombustible;

    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<Motocicleta.Uso> cmbUso;

    @FXML private TextField txtCapacidad;
    @FXML private TextField txtEjes;

    @FXML private ComboBox<String> cmbModoPropietario;
    @FXML private javafx.scene.layout.GridPane panelPropietario;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private Label lblMensaje;

    private final VehiculoRepository vehiculoRepository =
            new VehiculoRepository();

    private Vehiculo vehiculoEnEdicion;
    private boolean modoEdicion = false;

    // se ejecuta al abrir el formulario
    @FXML
    public void initialize() {

        cmbTipo.getItems().setAll(
                "Auto",
                "Motocicleta",
                "Camión"
        );

        cmbCombustible.getItems().setAll(
                Auto.Combustible.values()
        );

        cmbUso.getItems().setAll(
                Motocicleta.Uso.values()
        );

        cmbModoPropietario.getItems().setAll(
                "Propietario existente",
                "Nuevo propietario"
        );

        cmbTipo.setOnAction(event -> actualizarCamposTipo());

        cmbModoPropietario.setOnAction(
                event -> actualizarCamposPropietario()
        );

        ocultarPaneles();

        lblMensaje.setText("");
    }

    // muestra solamente los campos del tipo seleccionado
    private void actualizarCamposTipo() {

        ocultarPaneles();

        String tipo = cmbTipo.getValue();

        if (tipo == null) {
            return;
        }

        switch (tipo) {

            case "Auto":
                mostrarPanel(panelAuto);
                break;

            case "Motocicleta":
                mostrarPanel(panelMoto);
                break;

            case "Camión":
                mostrarPanel(panelCamion);
                break;
        }
    }

    // oculta los paneles específicos
    private void ocultarPaneles() {

        ocultarPanel(panelAuto);
        ocultarPanel(panelMoto);
        ocultarPanel(panelCamion);
    }

    private void ocultarPanel(javafx.scene.layout.GridPane panel) {
        panel.setVisible(false);
        panel.setManaged(false);
    }

    private void mostrarPanel(javafx.scene.layout.GridPane panel) {
        panel.setVisible(true);
        panel.setManaged(true);
    }

    // actualiza los campos según el modo de propietario
    private void actualizarCamposPropietario() {

        String modo = cmbModoPropietario.getValue();

        boolean propietarioNuevo =
                "Nuevo propietario".equals(modo);

        txtNombre.setDisable(!propietarioNuevo);
        txtTelefono.setDisable(!propietarioNuevo);

        if (!propietarioNuevo) {
            txtNombre.clear();
            txtTelefono.clear();
        }
    }

    // guarda un vehículo nuevo o actualiza uno existente
    @FXML
    private void guardarVehiculo() {

        try {

            validarCamposGenerales();

            Vehiculo vehiculo = crearVehiculo();

            if (modoEdicion) {

                // actualiza el vehículo existente
                vehiculoRepository.actualizarVehiculo(vehiculo);

                lblMensaje.setText(
                        "Vehículo actualizado correctamente."
                );

            } else {

                // registra un vehículo nuevo
                Propietario propietario = obtenerPropietario();

                vehiculoRepository.registrarVehiculo(
                        vehiculo,
                        propietario
                );

                lblMensaje.setText(
                        "Vehículo registrado correctamente."
                );
            }

            Stage ventana = (Stage) lblMensaje.getScene().getWindow();
            ventana.close();

        } catch (NumberFormatException e) {

            lblMensaje.setText(
                    "Revise los campos numéricos. Deben contener valores válidos."
            );

        } catch (SQLException | IllegalArgumentException
                 | IllegalStateException e) {

            lblMensaje.setText(
                    "No se pudo guardar el vehículo: " + e.getMessage()
            );
        }
    }


    // valida los campos comunes
    private void validarCamposGenerales() {

        if (cmbTipo.getValue() == null) {
            throw new IllegalArgumentException(
                    "Seleccione un tipo de vehículo."
            );
        }

        if (estaVacio(txtPatente)
                || estaVacio(txtMarca)
                || estaVacio(txtModelo)
                || estaVacio(txtAnio)
                || estaVacio(txtKilometraje)) {

            throw new IllegalArgumentException(
                    "Complete todos los datos generales del vehículo."
            );
        }

        int anio = Integer.parseInt(txtAnio.getText().trim());
        long kilometraje = Long.parseLong(
                txtKilometraje.getText().trim()
        );

        if (anio < 1980 || anio > Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "El año debe estar entre 1980 y el año actual."
            );
        }

        if (kilometraje < 0) {
            throw new IllegalArgumentException(
                    "El kilometraje no puede ser negativo."
            );
        }
    }

    // construye el objeto según el tipo seleccionado
    private Vehiculo crearVehiculo() {

        String patente = txtPatente.getText().trim();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();

        int anio = Integer.parseInt(txtAnio.getText().trim());
        long kilometraje = Long.parseLong(
                txtKilometraje.getText().trim()
        );

        switch (cmbTipo.getValue()) {

            case "Auto":

                if (estaVacio(txtPuertas)
                        || cmbCombustible.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Complete las puertas y el combustible."
                    );
                }

                int puertas = Integer.parseInt(
                        txtPuertas.getText().trim()
                );

                return new Auto(
                        patente,
                        marca,
                        modelo,
                        anio,
                        kilometraje,
                        puertas,
                        cmbCombustible.getValue()
                );

            case "Motocicleta":

                if (estaVacio(txtCilindrada)
                        || cmbUso.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Complete la cilindrada y el uso."
                    );
                }

                int cilindrada = Integer.parseInt(
                        txtCilindrada.getText().trim()
                );

                return new Motocicleta(
                        patente,
                        marca,
                        modelo,
                        anio,
                        kilometraje,
                        cilindrada,
                        cmbUso.getValue()
                );

            case "Camión":

                if (estaVacio(txtCapacidad)
                        || estaVacio(txtEjes)) {
                    throw new IllegalArgumentException(
                            "Complete la capacidad de carga y los ejes."
                    );
                }

                double capacidad = Double.parseDouble(
                        txtCapacidad.getText().trim()
                );

                int ejes = Integer.parseInt(
                        txtEjes.getText().trim()
                );

                return new Camion(
                        patente,
                        marca,
                        modelo,
                        anio,
                        kilometraje,
                        capacidad,
                        ejes
                );

            default:
                throw new IllegalArgumentException(
                        "Tipo de vehículo no válido."
                );
        }
    }

    // busca un propietario existente o construye uno nuevo
    private Propietario obtenerPropietario() throws SQLException {

        String modo = cmbModoPropietario.getValue();

        if (modo == null) {
            throw new IllegalArgumentException(
                    "Seleccione cómo asociar al propietario."
            );
        }

        String rut = validarYNormalizarRut(txtRut.getText());
        txtRut.setText(rut);

        if (rut.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el RUT del propietario."
            );
        }

        if (modo.equals("Propietario existente")) {

            Propietario propietario =
                    vehiculoRepository.buscarPropietario(rut);

            if (propietario == null) {
                throw new IllegalArgumentException(
                        "No existe un propietario con ese RUT."
                );
            }

            return propietario;
        }

        if (modo.equals("Nuevo propietario")) {

            if (estaVacio(txtNombre) || estaVacio(txtTelefono)) {
                throw new IllegalArgumentException(
                        "Complete el nombre y teléfono del propietario."
                );
            }

            String telefono = txtTelefono.getText().trim();

            if (!telefono.matches("[0-9]{9}")) {
                throw new IllegalArgumentException(
                        "El teléfono debe contener exactamente 9 dígitos."
                );
            }

            return new Propietario(
                    rut,
                    txtNombre.getText().trim(),
                    telefono
            );
        }

        throw new IllegalArgumentException(
                "Modo de propietario no válido."
        );
    }

    // comprueba si un campo está vacío
    private boolean estaVacio(TextField campo) {
        return campo.getText() == null
                || campo.getText().trim().isEmpty();
    }

    // cancela el registro y cierra la ventana
    @FXML
    private void cancelar() {
        Stage ventana = (Stage) lblMensaje.getScene().getWindow();
        ventana.close();
    }

    // prepara el formulario para editar un vehículo existente
    public void prepararEdicion(Vehiculo vehiculo) {

        this.vehiculoEnEdicion = vehiculo;
        this.modoEdicion = true;

        cmbTipo.setValue(vehiculo.getTipo());
        cmbTipo.setDisable(true);

        txtPatente.setText(vehiculo.getPatente());
        txtPatente.setDisable(true);

        txtMarca.setText(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        txtAnio.setText(String.valueOf(vehiculo.getAnioFabricacion()));
        txtKilometraje.setText(String.valueOf(vehiculo.getKilometraje()));

        if (vehiculo instanceof Auto) {

            Auto auto = (Auto) vehiculo;

            txtPuertas.setText(String.valueOf(auto.getCantidadPuertas()));
            cmbCombustible.setValue(auto.getCombustible());

        } else if (vehiculo instanceof Motocicleta) {

            Motocicleta moto = (Motocicleta) vehiculo;

            txtCilindrada.setText(String.valueOf(moto.getCilindrada()));
            cmbUso.setValue(moto.getUso());

        } else if (vehiculo instanceof Camion) {

            Camion camion = (Camion) vehiculo;

            txtCapacidad.setText(String.valueOf(camion.getCapacidadCarga()));
            txtEjes.setText(String.valueOf(camion.getCantidadEjes()));
        }

        actualizarCamposTipo();

        cmbModoPropietario.setValue("Propietario existente");
        cmbModoPropietario.setDisable(true);

        txtRut.setText(vehiculo.getPropietario().getRut());
        txtNombre.setText(vehiculo.getPropietario().getNombreCompleto());
        txtTelefono.setText(vehiculo.getPropietario().getTelefono());

        txtRut.setDisable(true);
        txtNombre.setDisable(true);
        txtTelefono.setDisable(true);

        lblMensaje.setText("Editando vehículo " + vehiculo.getPatente());
        Stage ventana = (Stage) lblMensaje.getScene().getWindow();
        ventana.setTitle("MotorSur - Editar vehículo");
    }


    // normaliza y valida un RUT
    private String validarYNormalizarRut(String rut) {

        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el RUT del propietario."
            );
        }

        // elimina puntos, espacios y convierte k a mayúscula
        String rutLimpio = rut.replace(".", "")
                .replace("-", "")
                .trim()
                .toUpperCase();

        if (!rutLimpio.matches("[0-9]{7,8}[0-9K]")) {
            throw new IllegalArgumentException(
                    "El formato del RUT no es válido."
            );
        }

        String cuerpo = rutLimpio.substring(0, rutLimpio.length() - 1);
        char digitoIngresado = rutLimpio.charAt(rutLimpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {

            suma += Character.getNumericValue(cuerpo.charAt(i))
                    * multiplicador;

            multiplicador++;

            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }

        int resto = 11 - (suma % 11);

        char digitoCalculado;

        if (resto == 11) {
            digitoCalculado = '0';
        } else if (resto == 10) {
            digitoCalculado = 'K';
        } else {
            digitoCalculado = (char) ('0' + resto);
        }

        if (digitoIngresado != digitoCalculado) {
            throw new IllegalArgumentException(
                    "El RUT ingresado no es válido. Revise su dígito verificador."
            );
        }

        return cuerpo + "-" + digitoCalculado;
    }


}

