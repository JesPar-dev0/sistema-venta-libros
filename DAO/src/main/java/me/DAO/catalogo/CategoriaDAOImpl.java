package me.DAO.catalogo;

import me.DBManager.TransactionContext;
import me.Model.catalogo.Categoria;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAOImpl implements CategoriaDAO {
    @Override
    public void insertar(Categoria categoria) {
        String sql = "INSERT INTO CATEGORIA (nombre, descripcion, activo, usuario_creacion, fecha_creacion) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, categoria.getNombre());
            if (categoria.getDescripcion() != null) statement.setString(2, categoria.getDescripcion());
            else statement.setNull(2, java.sql.Types.VARCHAR);
            statement.setBoolean(3, categoria.isActivo());
            statement.setString(4, categoria.getUsuarioCreacion());
            if (categoria.getFechaCreacion() == null) categoria.setFechaCreacion(LocalDateTime.now());
            statement.setTimestamp(5, Timestamp.valueOf(categoria.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) categoria.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar la categoría.", e);}
    }

    @Override
    public void modificar(Categoria categoria) {
        String sql = "UPDATE CATEGORIA SET nombre = ?, descripcion = ?, activo = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setString(1, categoria.getNombre());
            if (categoria.getDescripcion() != null) statement.setString(2, categoria.getDescripcion());
            else statement.setNull(2, java.sql.Types.VARCHAR);
            statement.setBoolean(3, categoria.isActivo());
            statement.setInt(4, categoria.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar la categoría.", e);}
    }

    @Override
    public void eliminar(Integer idCategoria) {
        String sql = "UPDATE CATEGORIA SET activo = FALSE WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idCategoria);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar la categoría.", e);}
    }

    @Override
    public void reactivar(int idCategoria) {
        String sql = "UPDATE CATEGORIA SET activo = TRUE WHERE id = ? AND activo = FALSE";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idCategoria);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo reactivar la categoría.", e);}
    }

    @Override
    public Categoria leer(Integer idCategoria) {
        String sql = "SELECT * FROM CATEGORIA WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idCategoria);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearCategoria(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer la categoría por id.", e);}
        return null;
    }

    @Override
    public List<Categoria> listarTodas(boolean activos) {
        String sql = "SELECT * FROM CATEGORIA WHERE activo = ?";
        List<Categoria> categorias = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setBoolean(1, activos);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) categorias.add(mapearCategoria(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar las categorías.", e);}
        return categorias;
    }

    private Categoria mapearCategoria(ResultSet resultSet) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(resultSet.getInt("id"));
        categoria.setNombre(resultSet.getString("nombre"));
        categoria.setDescripcion(resultSet.getString("descripcion"));
        categoria.setActivo(resultSet.getBoolean("activo"));
        categoria.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        categoria.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return categoria;
    }
}

