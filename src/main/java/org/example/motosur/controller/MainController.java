
package org.example.motosur.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import org.example.motosur.model.Vehiculo;
import org.example.motosur.repository.VehiculoRepository;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.scene.control.TableRow;

// controlador de la ventana principal de MotorSur
public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbFiltroTipo;

    @FXML
    private TableView<Vehiculo> tablaVehiculos;

    @FXML
    private TableColumn<Vehiculo, String> colPatente;

    @FXML
    private TableColumn<Vehiculo, String> colTipo;

    @FXML
    private TableColumn<Vehiculo, String> colPropietario;

    @FXML
    private TableColumn<Vehiculo, String> colEstado;

    @FXML
    private TableColumn<Vehiculo, String> colCosto;

    @FXML
    private Label lblTotalVehiculos;

    @FXML
    private Label lblValorTotal;

    @FXML
    private Label lblMensaje;

    // repository: centraliza las operaciones con los datos
    private final VehiculoRepository vehiculoRepository =
            new VehiculoRepository();

    // lista que contiene los vehículos cargados desde la base de datos
    // se utiliza como caché para mostrar y filtrar los datos en la tabla
    private final ObservableList<Vehiculo> listaVehiculos =
            FXCollections.observableArrayList();

    // lista que muestra los resultados del filtro en la tabla
    private final ObservableList<Vehiculo> listaFiltrada =
            FXCollections.observableArrayList();

    // se ejecuta cuando se carga la ventana
    @FXML
    public void initialize() {

        // configura las opciones del filtro
        cmbFiltroTipo.setItems(
                FXCollections.observableArrayList(
                        "Todos",
                        "Auto",
                        "Motocicleta",
                        "Camión"
                )
        );

        cmbFiltroTipo.setValue("Todos");

        // conecta la lista filtrada con la tabla
        tablaVehiculos.setItems(listaFiltrada);

        // aplica una clase visual según el estado del vehículo
        tablaVehiculos.setRowFactory(tabla -> new TableRow<>() {

            @Override
            protected void updateItem(Vehiculo vehiculo, boolean vacio) {
                super.updateItem(vehiculo, vacio);

                getStyleClass().removeAll(
                        "estado-recibido",
                        "estado-reparacion",
                        "estado-listo",
                        "estado-entregado"
                );

                if (vehiculo == null || vacio) {
                    return;
                }

                switch (vehiculo.getEstado()) {

                    case RECIBIDO ->
                            getStyleClass().add("estado-recibido");

                    case EN_REPARACION ->
                            getStyleClass().add("estado-reparacion");

                    case LISTO ->
                            getStyleClass().add("estado-listo");

                    case ENTREGADO ->
                            getStyleClass().add("estado-entregado");
                }
            }
        });


        // configura la información de cada columna
        colPatente.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getPatente()
                )
        );

        colTipo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getTipo()
                )
        );

        colPropietario.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getPropietario() != null
                                ? dato.getValue().getPropietario().getNombreCompleto()
                                : "Sin propietario"
                )
        );

        // muestra el estado con un nombre más legible
        colEstado.setCellValueFactory(datos -> {
            String estado = switch (datos.getValue().getEstado()) {
                case RECIBIDO -> "Recibido";
                case EN_REPARACION -> "En reparación";
                case LISTO -> "Listo";
                case ENTREGADO -> "Entregado";
            };

            return new ReadOnlyStringWrapper(estado);
        });

        colCosto.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        formatearCosto(
                                vehiculoRepository.calcularCostoFinal(
                                        dato.getValue()
                                )
                        )
                )
        );

        // actualiza los resultados cuando cambia el texto de búsqueda
        txtBuscar.textProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> filtrarVehiculos()
        );

        // actualiza los resultados cuando cambia el tipo seleccionado
        cmbFiltroTipo.valueProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> filtrarVehiculos()
        );

        // inicializa los indicadores
        lblTotalVehiculos.setText("0");
        lblValorTotal.setText("$0");

        // carga los datos desde MySQL
        cargarVehiculos();
    }

    // obtiene los vehículos desde la base de datos
    private void cargarVehiculos() {

        try {

            listaVehiculos.setAll(
                    vehiculoRepository.obtenerVehiculos()
            );

            actualizarIndicadores();
            filtrarVehiculos();

            lblMensaje.setText(
                    "Vehículos cargados correctamente."
            );

        } catch (SQLException e) {

            // Si MySQL no está disponible, la aplicación sigue abierta
            listaVehiculos.clear();
            listaFiltrada.clear();

            lblTotalVehiculos.setText("0");
            lblValorTotal.setText("$0");

            lblMensaje.setText(
                    "No se pudo conectar con la base de datos. "
                            + "Verifique la configuración de MySQL."
            );
        }
    }

    // actualiza el total de vehículos y el valor acumulado
    private void actualizarIndicadores() {

        int total = listaVehiculos.size();
        double valorTotal = 0;

        for (Vehiculo vehiculo : listaVehiculos) {

            valorTotal += vehiculoRepository.calcularCostoFinal(
                    vehiculo
            );
        }

        lblTotalVehiculos.setText(
                String.valueOf(total)
        );

        lblValorTotal.setText(
                formatearCosto(valorTotal)
        );
    }

    // aplica la búsqueda y el filtro por tipo
    private void filtrarVehiculos() {

        String texto = txtBuscar.getText();

        if (texto == null) {
            texto = "";
        }

        texto = texto.trim().toLowerCase();

        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.clear();

        for (Vehiculo vehiculo : listaVehiculos) {

            // comprueba si coincide con la búsqueda
            String patente = vehiculo.getPatente().toLowerCase();

            String nombrePropietario = "";
            String rutPropietario = "";

            if (vehiculo.getPropietario() != null) {

                nombrePropietario = vehiculo.getPropietario()
                        .getNombreCompleto()
                        .toLowerCase();

                rutPropietario = vehiculo.getPropietario()
                        .getRut()
                        .toLowerCase();
            }

            boolean coincideBusqueda =
                    patente.contains(texto)
                            || nombrePropietario.contains(texto)
                            || rutPropietario.contains(texto);


            // comprueba si coincide con el tipo seleccionado
            boolean coincideTipo =
                    tipoSeleccionado == null
                            || tipoSeleccionado.equals("Todos")
                            || vehiculo.getTipo().equals(tipoSeleccionado);

            if (coincideBusqueda && coincideTipo) {
                listaFiltrada.add(vehiculo);
            }
        }
    }

    // busca vehículos según el texto ingresado
    @FXML
    private void buscarVehiculos() {
        filtrarVehiculos();
    }

    // abre el formulario para registrar un vehículo
    @FXML
    private void abrirRegistro() {

        try {

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource(
                            "/org/example/motosur/view/registro-view.fxml"
                    )
            );

            javafx.scene.Parent root = loader.load();

            javafx.scene.Scene scene = new javafx.scene.Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource(
                            "/org/example/motosur/css/registro.css"
                    ).toExternalForm()
            );

            javafx.stage.Stage ventana = new javafx.stage.Stage();

            ventana.setTitle("MotorSur - Registrar vehículo");
            ventana.setScene(scene);
            ventana.initOwner(tablaVehiculos.getScene().getWindow());
            ventana.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            ventana.setResizable(false);

            ventana.showAndWait();

            // recarga la tabla después de cerrar el formulario
            cargarVehiculos();

        } catch (java.io.IOException e) {

            lblMensaje.setText(
                    "No se pudo abrir el formulario de registro."
            );
        }
    }


    // abre el formulario con los datos del vehículo seleccionado
    @FXML
    private void editarVehiculo() {

        Vehiculo seleccionado = tablaVehiculos.getSelectionModel()
                .getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText(
                    "Seleccione un vehículo para editar."
            );
            return;
        }

        if (seleccionado.getEstado().toString().equals("ENTREGADO")) {
            lblMensaje.setText(
                    "No se puede editar un vehículo que ya fue entregado."
            );
            return;
        }

        try {

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource(
                            "/org/example/motosur/view/registro-view.fxml"
                    )
            );

            javafx.scene.Parent root = loader.load();

            RegistroController controlador = loader.getController();

            controlador.prepararEdicion(seleccionado);

            javafx.scene.Scene scene = new javafx.scene.Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource(
                            "/org/example/motosur/css/registro.css"
                    ).toExternalForm()
            );

            javafx.stage.Stage ventana = new javafx.stage.Stage();

            ventana.setTitle("MotorSur - Editar vehículo");
            ventana.setScene(scene);
            ventana.initOwner(tablaVehiculos.getScene().getWindow());
            ventana.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            ventana.setResizable(false);

            ventana.showAndWait();

            cargarVehiculos();

        } catch (java.io.IOException e) {

            lblMensaje.setText(
                    "No se pudo abrir el formulario de edición."
            );
        }
    }


    // elimina el vehículo seleccionado
    @FXML
    private void eliminarVehiculo() {

        Vehiculo seleccionado = tablaVehiculos.getSelectionModel()
                .getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText(
                    "Seleccione un vehículo para eliminar."
            );
            return;
        }

        if (seleccionado.getEstado().toString().equals("ENTREGADO")) {
            lblMensaje.setText(
                    "No se puede eliminar un vehículo que ya fue entregado."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar vehículo");
        confirmacion.setContentText(
                "¿Está seguro de eliminar el vehículo con patente "
                        + seleccionado.getPatente() + "?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                vehiculoRepository.eliminarVehiculo(seleccionado);

                cargarVehiculos();

                lblMensaje.setText(
                        "Vehículo eliminado correctamente."
                );

            } catch (SQLException | IllegalStateException e) {

                lblMensaje.setText(
                        "No se pudo eliminar el vehículo: "
                                + e.getMessage()
                );
            }
        }
    }

    // avanza el estado del vehículo seleccionado
    @FXML
    private void avanzarEstado() {

        Vehiculo seleccionado = tablaVehiculos.getSelectionModel()
                .getSelectedItem();

        if (seleccionado == null) {
            lblMensaje.setText(
                    "Seleccione un vehículo para avanzar su estado."
            );
            return;
        }

        try {

            vehiculoRepository.avanzarEstado(seleccionado);

            cargarVehiculos();

            lblMensaje.setText(
                    "Estado del vehículo actualizado correctamente."
            );

        } catch (SQLException | IllegalStateException e) {

            lblMensaje.setText(
                    "No se pudo actualizar el estado: "
                            + e.getMessage()
            );
        }
    }

    // da formato al costo en pesos chilenos
    private String formatearCosto(double costo) {

        NumberFormat formato = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("es-CL")
        );

        formato.setMaximumFractionDigits(0);
        formato.setMinimumFractionDigits(0);

        return formato.format(costo);
    }
}


