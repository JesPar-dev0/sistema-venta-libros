package me.DAO.usuario;

import me.DBManager.TransactionContext;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DireccionEnvioDAOImpl implements DireccionEnvioDAO {
    @Override
    public void insertar(DireccionEnvio direccionEnvio) {
        String sql = "INSERT INTO DIRECCION_ENVIO (id_usuario, calle, distrito, ciudad, referencia, activo, " +
                "usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        if (direccionEnvio.getFechaCreacion() == null) direccionEnvio.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, direccionEnvio.getUsuario().getId());
            statement.setString(2, direccionEnvio.getCalle());
            statement.setString(3, direccionEnvio.getDistrito());
            statement.setString(4, direccionEnvio.getCiudad());
            if (direccionEnvio.getReferencia() != null) {
                statement.setString(5, direccionEnvio.getReferencia());
            } else statement.setNull(5, java.sql.Types.VARCHAR);
            statement.setBoolean(6, direccionEnvio.isActivo());
            statement.setString(7, direccionEnvio.getUsuarioCreacion());
            statement.setTimestamp(8, Timestamp.valueOf(direccionEnvio.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {direccionEnvio.setId(keys.getInt(1));}
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar la dirección de envío.", e);}
    }

    @Override
    public void modificar(DireccionEnvio direccionEnvio) {
        String sql = "UPDATE DIRECCION_ENVIO SET id_usuario = ?, calle = ?, distrito = ?, ciudad = ?, " +
                "referencia = ?, activo = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, direccionEnvio.getUsuario().getId());
            statement.setString(2, direccionEnvio.getCalle());
            statement.setString(3, direccionEnvio.getDistrito());
            statement.setString(4, direccionEnvio.getCiudad());
            if (direccionEnvio.getReferencia() != null) statement.setString(5, direccionEnvio.getReferencia());
            else statement.setNull(5, java.sql.Types.VARCHAR);
            statement.setBoolean(6, direccionEnvio.isActivo());
            statement.setInt(7, direccionEnvio.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar la dirección de envío.", e);}
    }

    @Override
    public void eliminar(Integer idDireccionEnvio) {
        String sql = "UPDATE DIRECCION_ENVIO SET activo = FALSE WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idDireccionEnvio);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar la dirección de envío.", e);}
    }

    @Override
    public DireccionEnvio leer(Integer idDireccionEnvio) {
        String sql = "SELECT * FROM DIRECCION_ENVIO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idDireccionEnvio);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearDireccion(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer la dirección por id.", e);}
        return null;
    }

    @Override
    public List<DireccionEnvio> listarPorUsuario(int idUsuario) {
        String sql = "SELECT * FROM DIRECCION_ENVIO WHERE id_usuario = ? AND activo = TRUE";
        List<DireccionEnvio> direcciones = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) direcciones.add(mapearDireccion(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar las direcciones del usuario.", e);}
        return direcciones;
    }

    private DireccionEnvio mapearDireccion(ResultSet resultSet) throws SQLException {
        DireccionEnvio direccion = new DireccionEnvio();
        direccion.setId(resultSet.getInt("id"));
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id_usuario"));
        direccion.setUsuario(usuario);
        direccion.setCalle(resultSet.getString("calle"));
        direccion.setDistrito(resultSet.getString("distrito"));
        direccion.setCiudad(resultSet.getString("ciudad"));
        direccion.setReferencia(resultSet.getString("referencia"));
        direccion.setActivo(resultSet.getBoolean("activo"));
        direccion.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        direccion.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return direccion;
    }
}

