package me.DAO.venta;

import me.DBManager.TransactionContext;
import me.Model.usuario.BilleteraDigital;
import me.Model.usuario.MetodoPago;
import me.Model.usuario.TarjetaBancaria;
import me.Model.venta.Pago;
import me.Model.venta.Pedido;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class PagoDAOImpl implements PagoDAO {
    @Override
    public void insertar(Pago pago) {
        String sql = "INSERT INTO PAGO (id_pedido, id_metodo_pago, monto, transaccion_id, fecha_pago, " +
                "usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        if (pago.getFechaCreacion() == null) pago.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, pago.getPedido().getId());
            statement.setInt(2, pago.getMetodoPago().getId());
            statement.setDouble(3, pago.getMonto());
            statement.setString(4, pago.getTransaccionId());
            statement.setTimestamp(5, Timestamp.valueOf(pago.getFechaPago()));
            statement.setString(6, pago.getUsuarioCreacion());
            statement.setTimestamp(7, Timestamp.valueOf(pago.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) pago.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo registrar el pago.", e);}
    }

    @Override
    public void modificar(Pago pago) {
        String sql = "UPDATE PAGO SET id_pedido = ?, id_metodo_pago = ?, monto = ?, transaccion_id = ?, " +
                "fecha_pago = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, pago.getPedido().getId());
            statement.setInt(2, pago.getMetodoPago().getId());
            statement.setDouble(3, pago.getMonto());
            statement.setString(4, pago.getTransaccionId());
            statement.setTimestamp(5, Timestamp.valueOf(pago.getFechaPago()));
            statement.setInt(6, pago.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el pago.", e);}
    }

    @Override
    public Pago leer(Integer idPago) {
        String sql = "SELECT P.*, M.tipo_metodo FROM PAGO P JOIN METODO_PAGO M ON M.id = P.id_metodo_pago " +
                "WHERE P.id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idPago);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearPago(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el pago por id.", e);}
        return null;
    }

    @Override
    public void eliminar(Integer idPago) {
        String sql = "DELETE FROM PAGO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idPago);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar el pago.", e);}
    }

    @Override
    public Pago obtenerPorPedido(int idPedido) {
        String sql = "SELECT P.*, M.tipo_metodo FROM PAGO P JOIN METODO_PAGO M ON M.id = P.id_metodo_pago " +
                "WHERE P.id_pedido = ?;";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idPedido);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearPago(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el pago por pedido.", e);}
        return null;
    }

    private Pago mapearPago(ResultSet resultSet) throws SQLException {
        Pago pago = new Pago();
        pago.setId(resultSet.getInt("id"));
        Pedido pedido = new Pedido();
        pedido.setId(resultSet.getInt("id_pedido"));
        pago.setPedido(pedido);
        String tipoMetodo = resultSet.getString("tipo_metodo");
        MetodoPago metodoPago;
        if ("TARJETA_BANCARIA".equals(tipoMetodo)) metodoPago = new TarjetaBancaria();
        else metodoPago = new BilleteraDigital();
        metodoPago.setId(resultSet.getInt("id_metodo_pago"));
        pago.setMetodoPago(metodoPago);
        pago.setMonto(resultSet.getDouble("monto"));
        pago.setTransaccionId(resultSet.getString("transaccion_id"));
        pago.setFechaPago(resultSet.getTimestamp("fecha_pago").toLocalDateTime());
        pago.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        pago.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return pago;
    }
}

