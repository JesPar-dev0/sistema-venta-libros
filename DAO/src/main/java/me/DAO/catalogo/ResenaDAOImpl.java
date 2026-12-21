package me.DAO.catalogo;

import me.DBManager.TransactionContext;
import me.Model.catalogo.Libro;
import me.Model.catalogo.Resena;
import me.Model.usuario.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResenaDAOImpl implements ResenaDAO {
    @Override
    public void insertar(Resena resena) {
        String sql = "INSERT INTO RESENA (puntuacion, comentario, fecha, id_libro, id_usuario, " +
                "usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, resena.getPuntuacion());
            if (resena.getComentario() == null) statement.setNull(2, java.sql.Types.VARCHAR);
            else statement.setString(2, resena.getComentario());
            statement.setTimestamp(3, Timestamp.valueOf(resena.getFecha()));
            statement.setInt(4, resena.getLibro().getId());
            statement.setInt(5, resena.getUsuario().getId());
            statement.setString(6, resena.getUsuarioCreacion());
            if (resena.getFechaCreacion() == null) resena.setFechaCreacion(LocalDateTime.now());
            statement.setTimestamp(7, Timestamp.valueOf(resena.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) resena.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar la reseña.", e);}
    }

    @Override
    public void modificar(Resena resena) {
        String sql = "UPDATE RESENA SET puntuacion = ?, comentario = ?, fecha = ?, id_libro = ?, " +
                "id_usuario = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, resena.getPuntuacion());
            if (resena.getComentario() == null) statement.setNull(2, java.sql.Types.VARCHAR);
            else statement.setString(2, resena.getComentario());
            statement.setTimestamp(3, Timestamp.valueOf(resena.getFecha()));
            statement.setInt(4, resena.getLibro().getId());
            statement.setInt(5, resena.getUsuario().getId());
            statement.setInt(6, resena.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar la reseña.", e);}
    }

    @Override
    public Resena leer(Integer idResena) {
        String sql = "SELECT * FROM RESENA WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idResena);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearResena(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer la reseña por id.", e);}
        return null;
    }

    @Override
    public void eliminar(Integer idResena) {
        String sql = "DELETE FROM RESENA WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idResena);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar la reseña.", e);}
    }

    @Override
    public List<Resena> listarPorLibro(int idLibro, int limite, int pagina) {
        String sql = "SELECT * FROM RESENA WHERE id_libro = ? LIMIT ? OFFSET ?";
        List<Resena> resenas = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idLibro);
            statement.setInt(2, limite);
            statement.setInt(3, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) resenas.add(mapearResena(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar las reseñas del libro.", e);}
        return resenas;
    }

    @Override
    public List<Resena> listarPorUsuario(int idUsuario, int limite, int pagina) {
        String sql = "SELECT * FROM RESENA WHERE id_usuario = ? LIMIT ? OFFSET ?";
        List<Resena> resenas = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.setInt(2, limite);
            statement.setInt(3, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) resenas.add(mapearResena(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar las reseñas del usuario.", e);}
        return resenas;
    }

    private Resena mapearResena(ResultSet resultSet) throws SQLException {
        Resena resena = new Resena();
        resena.setId(resultSet.getInt("id"));
        resena.setPuntuacion(resultSet.getInt("puntuacion"));
        resena.setComentario(resultSet.getString("comentario"));
        resena.setFecha(resultSet.getTimestamp("fecha").toLocalDateTime());
        Libro libro = new Libro();
        libro.setId(resultSet.getInt("id_libro"));
        resena.setLibro(libro);
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id_usuario"));
        resena.setUsuario(usuario);
        resena.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        resena.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return resena;
    }
}

