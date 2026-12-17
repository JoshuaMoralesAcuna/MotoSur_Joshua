
package org.example.motosur.dao;

import org.example.motosur.config.ConexionBD;
import org.example.motosur.model.Auto;
import org.example.motosur.model.Camion;
import org.example.motosur.model.EstadoVehiculo;
import org.example.motosur.model.Motocicleta;
import org.example.motosur.model.Propietario;
import org.example.motosur.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VehiculoMySQLDAO implements VehiculoDAO {

    // consulta todos los vehiculos y sus datos relacionados
    @Override
    public List<Vehiculo> obtenerTodos() throws SQLException {

        Map<String, Propietario> propietarios = new LinkedHashMap<>();
        List<Vehiculo> vehiculos = new ArrayList<>();

        String sql = """
                SELECT v.*, p.rut, p.nombre_completo, p.telefono,
                       t.nombre AS tipo,
                       e.orden_estado,
                       a.cantidad_puertas, a.combustible,
                       m.cilindrada, m.uso,
                       c.capacidad_carga, c.cantidad_ejes
                FROM vehiculo v
                INNER JOIN propietario p
                    ON v.id_propietario = p.id_propietario
                INNER JOIN tipo_vehiculo t
                    ON v.id_tipo = t.id_tipo
                INNER JOIN estado_vehiculo e
                    ON v.id_estado = e.id_estado
                LEFT JOIN auto a
                    ON v.id_vehiculo = a.id_vehiculo
                LEFT JOIN motocicleta m
                    ON v.id_vehiculo = m.id_vehiculo
                LEFT JOIN camion c
                    ON v.id_vehiculo = c.id_vehiculo
                ORDER BY v.patente
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                String rut = resultado.getString("rut");

                Propietario propietario = propietarios.get(rut);

                if (propietario == null) {
                    propietario = new Propietario(
                            rut,
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")
                    );

                    propietarios.put(rut, propietario);
                }

                String tipo = resultado.getString("tipo");
                Vehiculo vehiculo;

                switch (tipo) {

                    case "Auto" -> vehiculo = new Auto(
                            resultado.getString("patente"),
                            resultado.getString("marca"),
                            resultado.getString("modelo"),
                            resultado.getInt("anio_fabricacion"),
                            resultado.getLong("kilometraje"),
                            resultado.getInt("cantidad_puertas"),
                            Auto.Combustible.valueOf(
                                    resultado.getString("combustible")
                            )
                    );

                    case "Motocicleta" -> vehiculo = new Motocicleta(
                            resultado.getString("patente"),
                            resultado.getString("marca"),
                            resultado.getString("modelo"),
                            resultado.getInt("anio_fabricacion"),
                            resultado.getLong("kilometraje"),
                            resultado.getInt("cilindrada"),
                            Motocicleta.Uso.valueOf(
                                    resultado.getString("uso")
                            )
                    );

                    case "Camion" -> vehiculo = new Camion(
                            resultado.getString("patente"),
                            resultado.getString("marca"),
                            resultado.getString("modelo"),
                            resultado.getInt("anio_fabricacion"),
                            resultado.getLong("kilometraje"),
                            resultado.getDouble("capacidad_carga"),
                            resultado.getInt("cantidad_ejes")
                    );

                    default -> throw new SQLException(
                            "Tipo de vehiculo desconocido: " + tipo
                    );
                }

                propietario.agregarVehiculo(vehiculo);

                int ordenEstado = resultado.getInt("orden_estado");

                for (int i = 1; i < ordenEstado; i++) {
                    vehiculo.avanzarEstado();
                }

                vehiculos.add(vehiculo);
            }
        }

        return vehiculos;
    }

    // registra un vehiculo y sus datos particulares mediante una transaccion
    @Override
    public void insertar(Vehiculo vehiculo) throws SQLException {

        String sqlVehiculo = """
                INSERT INTO vehiculo
                (patente, marca, modelo, anio_fabricacion,
                 kilometraje, id_propietario, id_tipo, id_estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, 1)
                """;

        String sqlPropietario = """
                SELECT id_propietario
                FROM propietario
                WHERE rut = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                int idPropietario;

                try (PreparedStatement consulta =
                             conexion.prepareStatement(sqlPropietario)) {

                    consulta.setString(
                            1, vehiculo.getPropietario().getRut()
                    );

                    try (ResultSet resultado = consulta.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "El propietario no esta registrado."
                            );
                        }

                        idPropietario = resultado.getInt("id_propietario");
                    }
                }

                try (PreparedStatement sentencia = conexion.prepareStatement(
                        sqlVehiculo, Statement.RETURN_GENERATED_KEYS)) {

                    sentencia.setString(1, vehiculo.getPatente());
                    sentencia.setString(2, vehiculo.getMarca());
                    sentencia.setString(3, vehiculo.getModelo());
                    sentencia.setInt(4, vehiculo.getAnioFabricacion());
                    sentencia.setLong(5, vehiculo.getKilometraje());
                    sentencia.setInt(6, idPropietario);
                    sentencia.setInt(7, obtenerIdTipo(vehiculo));

                    sentencia.executeUpdate();

                    try (ResultSet claves = sentencia.getGeneratedKeys()) {

                        if (!claves.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el identificador del vehiculo."
                            );
                        }

                        int idVehiculo = claves.getInt(1);

                        insertarDatosEspecificos(
                                conexion, vehiculo, idVehiculo
                        );
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    // inserta los datos particulares segun el tipo de vehiculo
    private void insertarDatosEspecificos(
            Connection conexion, Vehiculo vehiculo, int idVehiculo)
            throws SQLException {

        String sql;

        if (vehiculo instanceof Auto auto) {

            sql = """
                    INSERT INTO auto
                    (id_vehiculo, cantidad_puertas, combustible)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, idVehiculo);
                sentencia.setInt(2, auto.getCantidadPuertas());
                sentencia.setString(3, auto.getCombustible().name());
                sentencia.executeUpdate();
            }

        } else if (vehiculo instanceof Motocicleta moto) {

            sql = """
                    INSERT INTO motocicleta
                    (id_vehiculo, cilindrada, uso)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, idVehiculo);
                sentencia.setInt(2, moto.getCilindrada());
                sentencia.setString(3, moto.getUso().name());
                sentencia.executeUpdate();
            }

        } else if (vehiculo instanceof Camion camion) {

            sql = """
                    INSERT INTO camion
                    (id_vehiculo, capacidad_carga, cantidad_ejes)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, idVehiculo);
                sentencia.setDouble(2, camion.getCapacidadCarga());
                sentencia.setInt(3, camion.getCantidadEjes());
                sentencia.executeUpdate();
            }
        }
    }

    // actualiza los datos generales y particulares del vehiculo
    @Override
    public void actualizar(Vehiculo vehiculo) throws SQLException {

        String sql = """
                UPDATE vehiculo
                SET marca = ?, modelo = ?,
                    anio_fabricacion = ?, kilometraje = ?
                WHERE patente = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sql)) {

                    sentencia.setString(1, vehiculo.getMarca());
                    sentencia.setString(2, vehiculo.getModelo());
                    sentencia.setInt(3, vehiculo.getAnioFabricacion());
                    sentencia.setLong(4, vehiculo.getKilometraje());
                    sentencia.setString(5, vehiculo.getPatente());

                    if (sentencia.executeUpdate() == 0) {
                        throw new SQLException(
                                "No se encontro el vehiculo."
                        );
                    }
                }

                actualizarDatosEspecificos(conexion, vehiculo);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    // actualiza los campos propios del tipo de vehiculo
    private void actualizarDatosEspecificos(
            Connection conexion, Vehiculo vehiculo) throws SQLException {

        String sql;

        if (vehiculo instanceof Auto auto) {

            sql = """
                    UPDATE auto
                    SET cantidad_puertas = ?, combustible = ?
                    WHERE id_vehiculo = (
                        SELECT id_vehiculo FROM vehiculo WHERE patente = ?
                    )
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, auto.getCantidadPuertas());
                sentencia.setString(2, auto.getCombustible().name());
                sentencia.setString(3, auto.getPatente());

                comprobarActualizacion(sentencia);
            }

        } else if (vehiculo instanceof Motocicleta moto) {

            sql = """
                    UPDATE motocicleta
                    SET cilindrada = ?, uso = ?
                    WHERE id_vehiculo = (
                        SELECT id_vehiculo FROM vehiculo WHERE patente = ?
                    )
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, moto.getCilindrada());
                sentencia.setString(2, moto.getUso().name());
                sentencia.setString(3, moto.getPatente());

                comprobarActualizacion(sentencia);
            }

        } else if (vehiculo instanceof Camion camion) {

            sql = """
                    UPDATE camion
                    SET capacidad_carga = ?, cantidad_ejes = ?
                    WHERE id_vehiculo = (
                        SELECT id_vehiculo FROM vehiculo WHERE patente = ?
                    )
                    """;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setDouble(1, camion.getCapacidadCarga());
                sentencia.setInt(2, camion.getCantidadEjes());
                sentencia.setString(3, camion.getPatente());

                comprobarActualizacion(sentencia);
            }
        }
    }

    // comprueba que se haya actualizado el registro particular
    private void comprobarActualizacion(PreparedStatement sentencia)
            throws SQLException {

        if (sentencia.executeUpdate() == 0) {
            throw new SQLException(
                    "No se encontraron los datos particulares del vehiculo."
            );
        }
    }

    // actualiza el estado de un vehiculo
    @Override
    public void actualizarEstado(
            String patente, EstadoVehiculo estado) throws SQLException {

        String sql = """
                UPDATE vehiculo
                SET id_estado = ?
                WHERE patente = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, estado.ordinal() + 1);
            sentencia.setString(2, patente);

            if (sentencia.executeUpdate() == 0) {
                throw new SQLException(
                        "No se encontro el vehiculo para actualizar su estado."
                );
            }
        }
    }

    // elimina un vehiculo. Sus datos particulares se eliminan en cascada
    @Override
    public void eliminar(String patente) throws SQLException {

        String sql = """
                DELETE FROM vehiculo
                WHERE patente = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, patente);

            if (sentencia.executeUpdate() == 0) {
                throw new SQLException(
                        "No se encontro el vehiculo que se desea eliminar."
                );
            }
        }
    }

    // obtiene el identificador del tipo de vehiculo
    private int obtenerIdTipo(Vehiculo vehiculo) throws SQLException {

        if (vehiculo instanceof Auto) {
            return 1;
        }

        if (vehiculo instanceof Motocicleta) {
            return 2;
        }

        if (vehiculo instanceof Camion) {
            return 3;
        }

        throw new SQLException("Tipo de vehiculo no reconocido.");
    }
}

