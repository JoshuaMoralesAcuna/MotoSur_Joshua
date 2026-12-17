
package org.example.motosur.dao;

import org.example.motosur.config.ConexionBD;
import org.example.motosur.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PropietarioMySQLDAO implements PropietarioDAO {

    // obtiene todos los propietarios registrados
    @Override
    public List<Propietario> obtenerTodos() throws SQLException {

        List<Propietario> propietarios = new ArrayList<>();

        String sql = """
                SELECT rut, nombre_completo, telefono
                FROM propietario
                ORDER BY nombre_completo
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Propietario propietario = new Propietario(
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono")
                );

                propietarios.add(propietario);
            }
        }

        return propietarios;
    }

    // busca un propietario por su RUT
    @Override
    public Propietario obtenerPorRut(String rut) throws SQLException {

        String sql = """
                SELECT rut, nombre_completo, telefono
                FROM propietario
                WHERE rut = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Propietario(
                            resultado.getString("rut"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")
                    );
                }
            }
        }

        return null;
    }

    // registra un propietario nuevo
    @Override
    public void insertar(Propietario propietario) throws SQLException {

        String sql = """
                INSERT INTO propietario
                (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, propietario.getRut());
            sentencia.setString(2, propietario.getNombreCompleto());
            sentencia.setString(3, propietario.getTelefono());

            sentencia.executeUpdate();
        }
    }

    // actualiza los datos de un propietario existente
    @Override
    public void actualizar(Propietario propietario) throws SQLException {

        String sql = """
                UPDATE propietario
                SET nombre_completo = ?, telefono = ?
                WHERE rut = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, propietario.getNombreCompleto());
            sentencia.setString(2, propietario.getTelefono());
            sentencia.setString(3, propietario.getRut());

            int filasActualizadas = sentencia.executeUpdate();

            if (filasActualizadas == 0) {
                throw new SQLException(
                        "No se encontró el propietario que se desea actualizar."
                );
            }
        }
    }
}

