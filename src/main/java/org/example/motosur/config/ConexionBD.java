
package org.example.motosur.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // configuracion predeterminada de la base de datos
    private static final String URL_PREDETERMINADA =
            "jdbc:mysql://localhost:3306/motosur?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String USUARIO_PREDETERMINADO = "root";

    // obtiene una conexion con MySQL
    public static Connection obtenerConexion() throws SQLException {

        String url = System.getenv("MOTORSUR_DB_URL");
        String usuario = System.getenv("MOTORSUR_DB_USER");
        String contrasena = System.getenv("MOTORSUR_DB_PASSWORD");

        // si no existen variables de entorno, utiliza los valores predeterminados
        if (url == null || url.isBlank()) {
            url = URL_PREDETERMINADA;
        }

        if (usuario == null || usuario.isBlank()) {
            usuario = USUARIO_PREDETERMINADO;
        }

        if (contrasena == null) {
            contrasena = "";
        }

        return DriverManager.getConnection(url, usuario, contrasena);
    }
}

