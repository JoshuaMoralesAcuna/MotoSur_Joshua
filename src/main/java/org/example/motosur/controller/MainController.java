
package org.example.motosur.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import org.example.motosur.model.Vehiculo;

// controlador de la ventana principal de MotorSur
public class MainController {

    // campo de búsqueda
    @FXML
    private TextField txtBuscar;

    // selector para filtrar por tipo de vehículo
    @FXML
    private ComboBox<String> cmbFiltroTipo;

    // tabla principal
    @FXML
    private TableView<Vehiculo> tablaVehiculos;

    // columnas de la tabla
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

    // indicadores de la ventana
    @FXML
    private Label lblTotalVehiculos;

    @FXML
    private Label lblValorTotal;

    // area para mostrar mensajes
    @FXML
    private Label lblMensaje;

    // se ejecuta cuando se carga la ventana
// Se ejecuta cuando se carga la ventana.
    @FXML
    public void initialize() {

        cmbFiltroTipo.setItems(
                FXCollections.observableArrayList(
                        "Todos",
                        "Auto",
                        "Motocicleta",
                        "Camión"
                )
        );

        cmbFiltroTipo.setValue("Todos");

        lblTotalVehiculos.setText("0");
        lblValorTotal.setText("$0");
    }

    // busca vehículos según el texto ingresado
    @FXML
    private void buscarVehiculos() {
        lblMensaje.setText("La búsqueda se implementará en el siguiente paso.");
    }

    // abre el formulario para registrar un vehículo
    @FXML
    private void abrirRegistro() {
        lblMensaje.setText("El formulario de registro se implementará próximamente.");
    }

    // edita el vehículo seleccionado
    @FXML
    private void editarVehiculo() {
        lblMensaje.setText("La edición se implementará próximamente.");
    }

    // elimina el vehículo seleccionado
    @FXML
    private void eliminarVehiculo() {
        lblMensaje.setText("La eliminación se implementará próximamente.");
    }

    // avanza el estado del vehículo seleccionado
    @FXML
    private void avanzarEstado() {
        lblMensaje.setText("El cambio de estado se implementará próximamente.");
    }
}

