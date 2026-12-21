package me.DBManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class DBManager {
    private static final String CONFIGURACION = "db";

    private DBManager() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            ResourceBundle config = ResourceBundle.getBundle(CONFIGURACION);
            String host = config.getString("db.host");
            String port = config.getString("db.port");
            String schema = config.getString("db.schema");
            String user = config.getString("db.user");
            String password = config.getString("db.password");

            String url = String.format("jdbc:mysql://%s:%s/%s", host, port, schema);
            return DriverManager.getConnection(url, user, password);
        } catch (MissingResourceException e) {
            throw new SQLException("No se encontró el archivo db.properties o falta alguna clave de configuración.", e);
        }
    }
}

