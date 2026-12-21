package me.DBManager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TransactionContextTest {
    private static final List<Driver> DRIVERS_ANTERIORES = new ArrayList<>();
    private static final DriverPrueba DRIVER = new DriverPrueba();

    @BeforeAll
    static void prepararDriver() throws SQLException {
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            DRIVERS_ANTERIORES.add(driver);
            DriverManager.deregisterDriver(driver);
        }
        DriverManager.registerDriver(DRIVER);
    }

    @AfterAll
    static void restaurarDrivers() throws SQLException {
        DriverManager.deregisterDriver(DRIVER);
        for (Driver driver : DRIVERS_ANTERIORES) DriverManager.registerDriver(driver);
    }

    @Test
    void reutilizaLaConexionHastaClose() throws SQLException {
        Connection primera;
        try {
            primera = TransactionContext.getConnection();
            assertSame(primera, TransactionContext.getConnection());
            assertFalse(primera.getAutoCommit());
            TransactionContext.commit();
            assertFalse(primera.isClosed());
        } finally {
            TransactionContext.close();
        }
        assertEquals(1, DRIVER.ultimaConexion.commits);
        assertEquals(0, DRIVER.ultimaConexion.rollbacks);
        assertEquals(1, DRIVER.ultimaConexion.cierres);
        assertTrue(primera.isClosed());

        try {
            assertNotSame(primera, TransactionContext.getConnection());
        } finally {
            TransactionContext.close();
        }
    }

    @Test
    void haceRollbackCuandoSeSolicita() throws SQLException {
        try {
            TransactionContext.getConnection();
            TransactionContext.rollback();
        } finally {
            TransactionContext.close();
        }
        assertEquals(0, DRIVER.ultimaConexion.commits);
        assertEquals(1, DRIVER.ultimaConexion.rollbacks);
        assertEquals(1, DRIVER.ultimaConexion.cierres);
    }

    @Test
    void dbManagerEntregaConexionesIndependientes() throws SQLException {
        try (Connection primera = DBManager.getConnection();
             Connection segunda = DBManager.getConnection()) {
            assertNotSame(primera, segunda);
        }
    }

    @Test
    void noComparteLaTransaccionConOtroHilo() throws SQLException, InterruptedException {
        try {
            Connection conexionPrincipal = TransactionContext.getConnection();
            AtomicReference<Connection> conexionOtroHilo = new AtomicReference<>();
            AtomicReference<Throwable> error = new AtomicReference<>();
            Thread hilo = new Thread(() -> {
                try {
                    conexionOtroHilo.set(TransactionContext.getConnection());
                } catch (Throwable e) {
                    error.set(e);
                } finally {
                    TransactionContext.close();
                }
            });
            hilo.setDaemon(true);
            hilo.start();
            hilo.join(5000);
            assertFalse(hilo.isAlive());
            assertNull(error.get());
            assertNotSame(conexionPrincipal, conexionOtroHilo.get());
        } finally {
            TransactionContext.close();
        }
    }

    private static class DriverPrueba implements Driver {
        private ConexionPrueba ultimaConexion;

        @Override
        public Connection connect(String url, Properties info) {
            if (!acceptsURL(url)) return null;
            ultimaConexion = new ConexionPrueba();
            return ultimaConexion.proxy();
        }

        @Override
        public boolean acceptsURL(String url) {
            return url.startsWith("jdbc:mysql://unit-test:");
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
            return new DriverPropertyInfo[0];
        }

        @Override
        public int getMajorVersion() { return 1; }

        @Override
        public int getMinorVersion() { return 0; }

        @Override
        public boolean jdbcCompliant() { return false; }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            throw new SQLFeatureNotSupportedException();
        }
    }

    private static class ConexionPrueba {
        private int commits;
        private int rollbacks;
        private int cierres;
        private boolean cerrada;
        private boolean autoCommit = true;

        private Connection proxy() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (objeto, metodo, argumentos) -> {
                        switch (metodo.getName()) {
                            case "setAutoCommit" -> {
                                autoCommit = (boolean) argumentos[0];
                                return null;
                            }
                            case "getAutoCommit" -> { return autoCommit; }
                            case "commit" -> {
                                commits++;
                                return null;
                            }
                            case "rollback" -> {
                                rollbacks++;
                                return null;
                            }
                            case "close" -> {
                                cierres++;
                                cerrada = true;
                                return null;
                            }
                            case "isClosed" -> { return cerrada; }
                            case "toString" -> { return "ConexionPrueba"; }
                            default -> throw new UnsupportedOperationException(metodo.getName());
                        }
                    });
        }
    }
}
