package me.DAO.catalogo;

import me.DBManager.TransactionContext;
import me.Model.catalogo.Libro;
import me.Model.catalogo.LibroGuardado;
import me.Model.usuario.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class LibroGuardadoDAOImpl implements LibroGuardadoDAO {
    @Override
    public void insertar(LibroGuardado libroGuardado) {
        String sql = "INSERT INTO LIBRO_GUARDADO (id_usuario, id_libro, tipo_lista, usuario_creacion, " +
                "fecha_creacion) VALUES (?, ?, ?, ?, ?)";
        if (libroGuardado.getFechaCreacion() == null) libroGuardado.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, libroGuardado.getUsuario().getId());
            statement.setInt(2, libroGuardado.getLibro().getId());
            statement.setString(3, libroGuardado.isFavorito() ? "FAVORITO" : "DESEADO");
            if (libroGuardado.getUsuarioCreacion() == null) statement.setNull(4, java.sql.Types.VARCHAR);
            else statement.setString(4, libroGuardado.getUsuarioCreacion());
            statement.setTimestamp(5, Timestamp.valueOf(libroGuardado.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) libroGuardado.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo guardar el libro en la lista.", e);}
    }

    @Override
    public void modificar(LibroGuardado libroGuardado) {
        String sql = "UPDATE LIBRO_GUARDADO SET id_usuario = ?, id_libro = ?, tipo_lista = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, libroGuardado.getUsuario().getId());
            statement.setInt(2, libroGuardado.getLibro().getId());
            statement.setString(3, libroGuardado.isFavorito() ? "FAVORITO" : "DESEADO");
            statement.setInt(4, libroGuardado.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el libro guardado.", e);}
    }

    @Override
    public LibroGuardado leer(Integer id) {
        String sql = "SELECT * FROM LIBRO_GUARDADO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearLibroGuardado(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el libro guardado.", e);}
        return null;
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM LIBRO_GUARDADO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo quitar el libro de la lista.", e);}
    }

    @Override
    public LibroGuardado obtener(int idUsuario, int idLibro, boolean favorito) {
        String sql = "SELECT * FROM LIBRO_GUARDADO WHERE id_usuario = ? AND id_libro = ? AND tipo_lista = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.setInt(2, idLibro);
            statement.setString(3, favorito ? "FAVORITO" : "DESEADO");
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearLibroGuardado(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el libro guardado.", e);}
        return null;
    }

    private LibroGuardado mapearLibroGuardado(ResultSet resultSet) throws SQLException {
        LibroGuardado libroGuardado = new LibroGuardado();
        libroGuardado.setId(resultSet.getInt("id"));
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id_usuario"));
        libroGuardado.setUsuario(usuario);
        Libro libro = new Libro();
        libro.setId(resultSet.getInt("id_libro"));
        libroGuardado.setLibro(libro);
        libroGuardado.setFavorito("FAVORITO".equals(resultSet.getString("tipo_lista")));
        libroGuardado.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        libroGuardado.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return libroGuardado;
    }
}
