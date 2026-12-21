package me.Business;

import me.Business.excepcion.BusinessLogicException;
import me.DBManager.TransactionContext;

import java.sql.SQLException;
import java.util.function.Supplier;

public final class OperacionBusiness {
    private OperacionBusiness() {
    }

    // Cada operación pública coordina sus DAO y termina su propia transacción.
    public static <T> T ejecutar(String mensaje, Supplier<T> operacion) {
        try {
            T resultado = operacion.get();
            TransactionContext.commit();
            return resultado;
        } catch (BusinessLogicException e) {
            TransactionContext.rollback();
            throw e;
        } catch (SQLException | RuntimeException e) {
            TransactionContext.rollback();
            throw new BusinessLogicException(mensaje, e);
        } finally {
            TransactionContext.close();
        }
    }

    public static void ejecutar(String mensaje, Runnable operacion) {
        ejecutar(mensaje, () -> {
            operacion.run();
            return null;
        });
    }
}
