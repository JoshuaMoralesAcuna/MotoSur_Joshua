
package org.example.motosur.dao;

import org.example.motosur.model.Propietario;

import java.sql.SQLException;
import java.util.List;

public interface PropietarioDAO {

    // obtiene todos los propietarios registrados
    List<Propietario> obtenerTodos() throws SQLException;

    // busca un propietario utilizando su RUT
    Propietario obtenerPorRut(String rut) throws SQLException;

    // registra un propietario nuevo
    void insertar(Propietario propietario) throws SQLException;

    // actualiza los datos de un propietario
    void actualizar(Propietario propietario) throws SQLException;
}

