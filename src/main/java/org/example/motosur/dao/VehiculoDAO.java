
package org.example.motosur.dao;

import org.example.motosur.model.EstadoVehiculo;
import org.example.motosur.model.Vehiculo;

import java.sql.SQLException;
import java.util.List;

public interface VehiculoDAO {

    // obtiene todos los vehiculos registrados en MySQL
    List<Vehiculo> obtenerTodos() throws SQLException;

    // registra un vehiculo nuevo
    void insertar(Vehiculo vehiculo) throws SQLException;

    // actualiza los datos de un vehiculo existente
    void actualizar(Vehiculo vehiculo) throws SQLException;

    // actualiza el estado de un vehiculo
    void actualizarEstado(String patente, EstadoVehiculo estado)
            throws SQLException;

    // elimina un vehiculo mediante su patente
    void eliminar(String patente) throws SQLException;
}

