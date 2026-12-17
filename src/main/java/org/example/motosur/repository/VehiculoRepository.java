
package org.example.motosur.repository;

import org.example.motosur.dao.PropietarioDAO;
import org.example.motosur.dao.PropietarioMySQLDAO;
import org.example.motosur.dao.VehiculoDAO;
import org.example.motosur.dao.VehiculoMySQLDAO;

import org.example.motosur.model.Auto;
import org.example.motosur.model.Camion;
import org.example.motosur.model.EstadoVehiculo;
import org.example.motosur.model.Motocicleta;
import org.example.motosur.model.Propietario;
import org.example.motosur.model.Vehiculo;

import java.sql.SQLException;
import java.util.List;

public class VehiculoRepository {

    private static final int MAX_AUTOS = 10;
    private static final int MAX_MOTOCICLETAS = 6;
    private static final int MAX_CAMIONES = 3;

    private final VehiculoDAO vehiculoDAO;
    private final PropietarioDAO propietarioDAO;

    // prepara los DAO que se comunicaran con MySQL
    public VehiculoRepository() {
        this.vehiculoDAO = new VehiculoMySQLDAO();
        this.propietarioDAO = new PropietarioMySQLDAO();
    }

    // obtiene todos los vehiculos desde MySQL
    public List<Vehiculo> obtenerVehiculos() throws SQLException {
        return vehiculoDAO.obtenerTodos();
    }

    // busca un vehiculo mediante su patente
    public Vehiculo buscarPorPatente(String patente) throws SQLException {

        if (patente == null || patente.isBlank()) {
            return null;
        }

        for (Vehiculo vehiculo : vehiculoDAO.obtenerTodos()) {
            if (vehiculo.getPatente().equalsIgnoreCase(patente.trim())) {
                return vehiculo;
            }
        }

        return null;
    }

    // obtiene un propietario mediante su RUT
    public Propietario buscarPropietario(String rut) throws SQLException {
        return propietarioDAO.obtenerPorRut(rut);
    }

    // registra un vehiculo y su propietario si corresponde
    public void registrarVehiculo(
            Vehiculo vehiculo, Propietario propietario) throws SQLException {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehiculo no puede ser nulo."
            );
        }

        if (propietario == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar o registrar un propietario."
            );
        }

        // recupera los vehiculos que ya existen en MySQL
        List<Vehiculo> vehiculosRegistrados = vehiculoDAO.obtenerTodos();

        // comprueba que la patente no este repetida
        for (Vehiculo registrado : vehiculosRegistrados) {
            if (registrado.getPatente().equalsIgnoreCase(vehiculo.getPatente())) {
                throw new IllegalStateException(
                        "Ya existe un vehiculo con esa patente."
                );
            }
        }

        Propietario propietarioBD =
                propietarioDAO.obtenerPorRut(propietario.getRut());

        boolean propietarioNuevo = propietarioBD == null;

        if (propietarioNuevo) {

            // todavía no se guarda en MySQL.
            propietarioBD = propietario;

        } else {

            // recupera la instancia que ya tiene asociados sus vehículos
            for (Vehiculo registrado : vehiculosRegistrados) {

                if (registrado.getPropietario().getRut()
                        .equalsIgnoreCase(propietario.getRut())) {

                    propietarioBD = registrado.getPropietario();
                    break;
                }
            }
        }

        // comprueba el limite de tres vehiculos por propietario
        if (!propietarioBD.puedeAgregarVehiculo()) {
            throw new IllegalStateException(
                    "El propietario ya tiene el maximo de 3 vehiculos."
            );
        }

        // comprueba los limites de vehiculos activos por tipo
        if (!hayCupoDisponible(vehiculo, vehiculosRegistrados)) {
            throw new IllegalStateException(
                    "Se alcanzo el maximo permitido de vehiculos de este tipo."
            );
        }

// registra el propietario solamente después de validar los límites
        if (propietarioNuevo) {
            propietarioDAO.insertar(propietarioBD);
        }

// asocia el propietario y registra el vehículo
        vehiculo.asignarPropietario(propietarioBD);
        vehiculoDAO.insertar(vehiculo);

// actualiza la relación en el modelo
        propietarioBD.agregarVehiculo(vehiculo);
    }

    // comprueba si existe espacio para registrar otro vehiculo
    private boolean hayCupoDisponible(
            Vehiculo nuevoVehiculo, List<Vehiculo> vehiculos) {

        int cantidad = 0;

        for (Vehiculo vehiculo : vehiculos) {

            if (vehiculo.getEstado() == EstadoVehiculo.ENTREGADO) {
                continue;
            }

            if (nuevoVehiculo instanceof Auto && vehiculo instanceof Auto) {
                cantidad++;

            } else if (nuevoVehiculo instanceof Motocicleta
                    && vehiculo instanceof Motocicleta) {
                cantidad++;

            } else if (nuevoVehiculo instanceof Camion
                    && vehiculo instanceof Camion) {
                cantidad++;
            }
        }

        if (nuevoVehiculo instanceof Auto) {
            return cantidad < MAX_AUTOS;
        }

        if (nuevoVehiculo instanceof Motocicleta) {
            return cantidad < MAX_MOTOCICLETAS;
        }

        if (nuevoVehiculo instanceof Camion) {
            return cantidad < MAX_CAMIONES;
        }

        return false;
    }

    // calcula el costo final considerando el descuento del propietario
    public double calcularCostoFinal(Vehiculo vehiculo) {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehiculo no puede ser nulo."
            );
        }

        double costo = vehiculo.calcularCostoBase();

        if (vehiculo.getPropietario() != null
                && vehiculo.getPropietario().tieneDescuento()) {
            costo = costo * 0.90;
        }

        return costo;
    }

    // actualiza los datos de un vehiculo existente
    public void actualizarVehiculo(Vehiculo vehiculo) throws SQLException {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehiculo no puede ser nulo."
            );
        }

        Vehiculo registrado = buscarPorPatente(vehiculo.getPatente());

        if (registrado == null) {
            throw new IllegalStateException(
                    "El vehiculo no esta registrado."
            );
        }

        if (registrado.getEstado() == EstadoVehiculo.ENTREGADO) {
            throw new IllegalStateException(
                    "No se puede editar un vehiculo entregado."
            );
        }

        vehiculoDAO.actualizar(vehiculo);
    }

    // avanza el estado del vehiculo y guarda el cambio en MySQL
    public void avanzarEstado(Vehiculo vehiculo) throws SQLException {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehiculo no puede ser nulo."
            );
        }

        Vehiculo registrado = buscarPorPatente(vehiculo.getPatente());

        if (registrado == null) {
            throw new IllegalStateException(
                    "El vehiculo no esta registrado."
            );
        }

        if (!registrado.getEstado().puedeAvanzar()) {
            throw new IllegalStateException(
                    "El vehiculo ya fue entregado y no puede avanzar."
            );
        }

        EstadoVehiculo siguiente =
                registrado.getEstado().siguienteEstado();

        vehiculoDAO.actualizarEstado(
                registrado.getPatente(), siguiente
        );
    }


    // elimina un vehiculo si todavia no ha sido entregado
    public void eliminarVehiculo(Vehiculo vehiculo) throws SQLException {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "El vehiculo no puede ser nulo."
            );
        }

        Vehiculo registrado = buscarPorPatente(vehiculo.getPatente());

        if (registrado == null) {
            throw new IllegalStateException(
                    "El vehiculo no esta registrado."
            );
        }

        if (registrado.getEstado() == EstadoVehiculo.ENTREGADO) {
            throw new IllegalStateException(
                    "No se puede eliminar un vehiculo entregado."
            );
        }

        // elimina primero el registro de MySQL
        vehiculoDAO.eliminar(registrado.getPatente());

        // actualiza la relacion del propietario
        if (registrado.getPropietario() != null) {
            registrado.getPropietario().quitarVehiculo(registrado);
        }
    }

}

