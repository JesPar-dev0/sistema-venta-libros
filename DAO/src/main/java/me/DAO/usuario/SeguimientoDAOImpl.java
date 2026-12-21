package me.DAO.usuario;

import me.DBManager.TransactionContext;
import me.Model.usuario.Seguimiento;
import me.Model.usuario.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class SeguimientoDAOImpl implements SeguimientoDAO {
    @Override
    public void insertar(Seguimiento seguimiento) {
        String sql = "INSERT INTO SEGUIMIENTO (id_seguidor, id_seguido, usuario_creacion, fecha_creacion) " +
                "VALUES (?, ?, ?, ?)";
        if (seguimiento.getFechaCreacion() == null) seguimiento.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, seguimiento.getSeguidor().getId());
            statement.setInt(2, seguimiento.getSeguido().getId());
            if (seguimiento.getUsuarioCreacion() == null) statement.setNull(3, java.sql.Types.VARCHAR);
            else statement.setString(3, seguimiento.getUsuarioCreacion());
            statement.setTimestamp(4, Timestamp.valueOf(seguimiento.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) seguimiento.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo registrar el seguimiento.", e);}
    }

    @Override
    public void modificar(Seguimiento seguimiento) {
        String sql = "UPDATE SEGUIMIENTO SET id_seguidor = ?, id_seguido = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, seguimiento.getSeguidor().getId());
            statement.setInt(2, seguimiento.getSeguido().getId());
            statement.setInt(3, seguimiento.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el seguimiento.", e);}
    }

    @Override
    public Seguimiento leer(Integer id) {
        String sql = "SELECT * FROM SEGUIMIENTO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearSeguimiento(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el seguimiento.", e);}
        return null;
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM SEGUIMIENTO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo dejar de seguir al usuario.", e);}
    }

    @Override
    public Seguimiento obtener(int idSeguidor, int idSeguido) {
        String sql = "SELECT * FROM SEGUIMIENTO WHERE id_seguidor = ? AND id_seguido = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idSeguidor);
            statement.setInt(2, idSeguido);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearSeguimiento(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el seguimiento.", e);}
        return null;
    }

    private Seguimiento mapearSeguimiento(ResultSet resultSet) throws SQLException {
        Seguimiento seguimiento = new Seguimiento();
        seguimiento.setId(resultSet.getInt("id"));
        Usuario seguidor = new Usuario();
        seguidor.setId(resultSet.getInt("id_seguidor"));
        seguimiento.setSeguidor(seguidor);
        Usuario seguido = new Usuario();
        seguido.setId(resultSet.getInt("id_seguido"));
        seguimiento.setSeguido(seguido);
        seguimiento.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        seguimiento.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return seguimiento;
    }
}
