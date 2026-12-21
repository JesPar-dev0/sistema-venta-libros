package me.DAO.usuario;

import me.DBManager.TransactionContext;
import me.Model.usuario.BilleteraDigital;
import me.Model.usuario.MetodoPago;
import me.Model.usuario.TarjetaBancaria;
import me.Model.usuario.Usuario;
import me.Model.venta.TipoTarjeta;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MetodoPagoDAOImpl implements MetodoPagoDAO {
    @Override
    public void insertar(MetodoPago metodoPago) {
        String sql = "INSERT INTO METODO_PAGO (id_usuario, titular, proveedor, alias, activo, tipo_metodo, " +
                "numero_tarjeta_enmascarado, fecha_vencimiento, tipo_tarjeta, numero_telefono_enmascarado, " +
                "plan_activo, usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (metodoPago.getFechaCreacion() == null) metodoPago.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, metodoPago.getUsuario().getId());
            statement.setString(2, metodoPago.getTitular());
            statement.setString(3, metodoPago.getProveedor());
            if (metodoPago.getAlias() != null) statement.setString(4, metodoPago.getAlias());
            else statement.setNull(4, java.sql.Types.VARCHAR);
            statement.setBoolean(5, metodoPago.isActivo());
            if (metodoPago instanceof TarjetaBancaria) {
                TarjetaBancaria tarjeta = (TarjetaBancaria) metodoPago;
                statement.setString(6, "TARJETA_BANCARIA");
                statement.setString(7, tarjeta.getNumeroTarjetaEnmascarado());
                statement.setDate(8, Date.valueOf(tarjeta.getFechaVencimiento()));
                statement.setString(9, tarjeta.getTipoTarjeta().name());
                statement.setNull(10, java.sql.Types.VARCHAR);
                statement.setNull(11, java.sql.Types.BOOLEAN);
            } else {
                BilleteraDigital billetera = (BilleteraDigital) metodoPago;
                statement.setString(6, "BILLETERA_DIGITAL");
                statement.setNull(7, java.sql.Types.VARCHAR);
                statement.setNull(8, java.sql.Types.DATE);
                statement.setNull(9, java.sql.Types.VARCHAR);
                statement.setString(10, billetera.getNumeroTelefonoEnmascarado());
                statement.setBoolean(11, billetera.isPlanActivo());
            }
            statement.setString(12, metodoPago.getUsuarioCreacion());
            statement.setTimestamp(13, Timestamp.valueOf(metodoPago.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) metodoPago.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar el método de pago.", e);}
    }

    @Override
    public void modificar(MetodoPago metodoPago) {
        String sql = "UPDATE METODO_PAGO SET id_usuario = ?, titular = ?, proveedor = ?, alias = ?, activo = ?, tipo_metodo = ?, " +
                "numero_tarjeta_enmascarado = ?, fecha_vencimiento = ?, tipo_tarjeta = ?, " +
                "numero_telefono_enmascarado = ?, plan_activo = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, metodoPago.getUsuario().getId());
            statement.setString(2, metodoPago.getTitular());
            statement.setString(3, metodoPago.getProveedor());
            if (metodoPago.getAlias() != null) statement.setString(4, metodoPago.getAlias());
            else statement.setNull(4, java.sql.Types.VARCHAR);
            statement.setBoolean(5, metodoPago.isActivo());
            if (metodoPago instanceof TarjetaBancaria) {
                TarjetaBancaria tarjeta = (TarjetaBancaria) metodoPago;
                statement.setString(6, "TARJETA_BANCARIA");
                statement.setString(7, tarjeta.getNumeroTarjetaEnmascarado());
                statement.setDate(8, Date.valueOf(tarjeta.getFechaVencimiento()));
                statement.setString(9, tarjeta.getTipoTarjeta().name());
                statement.setNull(10, java.sql.Types.VARCHAR);
                statement.setNull(11, java.sql.Types.BOOLEAN);
            } else {
                BilleteraDigital billetera = (BilleteraDigital) metodoPago;
                statement.setString(6, "BILLETERA_DIGITAL");
                statement.setNull(7, java.sql.Types.VARCHAR);
                statement.setNull(8, java.sql.Types.DATE);
                statement.setNull(9, java.sql.Types.VARCHAR);
                statement.setString(10, billetera.getNumeroTelefonoEnmascarado());
                statement.setBoolean(11, billetera.isPlanActivo());
            }
            statement.setInt(12, metodoPago.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el método de pago.", e);}
    }

    @Override
    public void eliminar(Integer idMetodoPago) {
        String sql = "UPDATE METODO_PAGO SET activo = FALSE WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idMetodoPago);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar el método de pago.", e);}
    }

    @Override
    public MetodoPago leer(Integer idMetodoPago) {
        String sql = "SELECT * FROM METODO_PAGO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idMetodoPago);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearMetodoPago(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el método de pago por id.", e);}
        return null;
    }

    @Override
    public List<MetodoPago> listarPorUsuario(int idUsuario) {
        String sql = "SELECT * FROM METODO_PAGO WHERE id_usuario = ? AND activo = TRUE";
        List<MetodoPago> metodosPago = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) metodosPago.add(mapearMetodoPago(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los métodos de pago del usuario.", e);}
        return metodosPago;
    }

    private MetodoPago mapearMetodoPago(ResultSet resultSet) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id_usuario"));
        String tipoMetodo = resultSet.getString("tipo_metodo");
        MetodoPago metodoPago;
        if ("TARJETA_BANCARIA".equals(tipoMetodo)) {
            TarjetaBancaria tarjeta = new TarjetaBancaria();
            tarjeta.setNumeroTarjetaEnmascarado(resultSet.getString("numero_tarjeta_enmascarado"));
            tarjeta.setFechaVencimiento(resultSet.getDate("fecha_vencimiento").toLocalDate());
            tarjeta.setTipoTarjeta(TipoTarjeta.valueOf(resultSet.getString("tipo_tarjeta")));
            metodoPago = tarjeta;
        } else {
            BilleteraDigital billetera = new BilleteraDigital();
            billetera.setNumeroTelefonoEnmascarado(resultSet.getString("numero_telefono_enmascarado"));
            billetera.setPlanActivo(resultSet.getBoolean("plan_activo"));
            metodoPago = billetera;
        }
        metodoPago.setId(resultSet.getInt("id"));
        metodoPago.setUsuario(usuario);
        metodoPago.setTitular(resultSet.getString("titular"));
        metodoPago.setProveedor(resultSet.getString("proveedor"));
        metodoPago.setAlias(resultSet.getString("alias"));
        metodoPago.setActivo(resultSet.getBoolean("activo"));
        metodoPago.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        metodoPago.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return metodoPago;
    }
}

