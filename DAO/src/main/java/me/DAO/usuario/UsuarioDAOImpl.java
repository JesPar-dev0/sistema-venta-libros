package me.DAO.usuario;

import me.DBManager.TransactionContext;
import me.Model.usuario.Rol;
import me.Model.usuario.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAOImpl implements UsuarioDAO {
    @Override
    public void insertar(Usuario usuario) {
        String sql = "INSERT INTO USUARIO (email, contrasenia, nombre, apellidos, fecha_nacimiento, activo, rol," +
                " tiempo_total, usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (usuario.getFechaCreacion() == null) usuario.setFechaCreacion(LocalDateTime.now());
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, usuario.getEmail());
            statement.setString(2, usuario.getContrasenia());
            statement.setString(3, usuario.getNombre());
            statement.setString(4, usuario.getApellidos());
            statement.setTimestamp(5, Timestamp.valueOf(usuario.getFechaNacimiento()));
            statement.setBoolean(6, usuario.isActivo());
            statement.setString(7, usuario.getRol().name());
            statement.setLong(8, usuario.getTiempoTotal().getSeconds());
            statement.setString(9, usuario.getUsuarioCreacion());
            statement.setTimestamp(10, Timestamp.valueOf(usuario.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) usuario.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar el usuario.", e);}
    }

    @Override
    public void modificar(Usuario usuario) {
        String sql = "UPDATE USUARIO SET email = ?, contrasenia = ?, nombre = ?, apellidos = ?, " +
                "fecha_nacimiento = ?, activo = ?, rol = ?, tiempo_total = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setString(1, usuario.getEmail());
            statement.setString(2, usuario.getContrasenia());
            statement.setString(3, usuario.getNombre());
            statement.setString(4, usuario.getApellidos());
            statement.setTimestamp(5, Timestamp.valueOf(usuario.getFechaNacimiento()));
            statement.setBoolean(6, usuario.isActivo());
            statement.setString(7, usuario.getRol().name());
            statement.setLong(8, usuario.getTiempoTotal().getSeconds());
            statement.setInt(9, usuario.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el usuario.", e);}
    }

    @Override
    public void eliminar(Integer idUsuario) {
        String sql = "UPDATE USUARIO SET activo = FALSE WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar el usuario.", e);}
    }

    @Override
    public void reactivar(int idUsuario) {
        String sql = "UPDATE USUARIO SET activo = TRUE WHERE id = ? AND activo = FALSE";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo reactivar el usuario.", e);}
    }

    @Override
    public void actualizarTiempoTotal(int idUsuario, Duration tiempoSesion) {
        String sql = "UPDATE USUARIO SET tiempo_total = tiempo_total + ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setLong(1, tiempoSesion.getSeconds());
            statement.setInt(2, idUsuario);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo actualizar el tiempo total del usuario.", e);}
    }

    @Override
    public Usuario leer(Integer idUsuario) {
        String sql = "SELECT * FROM USUARIO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearUsuario(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el usuario por id.", e);}
        return null;
    }

    @Override
    public Usuario obtenerPorEmail(String email) {
        String sql = "SELECT * FROM USUARIO WHERE email = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearUsuario(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el usuario por email.", e);}
        return null;
    }

    @Override
    public List<Usuario> buscarPorFiltro(String nombre, String apellidos, LocalDate fechaNacimiento,
                                        int limite, int pagina) {
        StringBuilder sql = new StringBuilder("SELECT * FROM USUARIO WHERE activo = TRUE ");
        if (nombre != null && !nombre.trim().isEmpty()) sql.append("AND nombre LIKE ? ");
        if (apellidos != null && !apellidos.trim().isEmpty()) sql.append("AND apellidos LIKE ? ");
        if (fechaNacimiento != null) sql.append("AND fecha_nacimiento >= ? AND fecha_nacimiento < ? ");
        sql.append("ORDER BY nombre, apellidos, id LIMIT ? OFFSET ?");
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql.toString())) {
            int index = 1;
            if (nombre != null && !nombre.trim().isEmpty()) statement.setString(index++, "%" + nombre.trim() + "%");
            if (apellidos != null && !apellidos.trim().isEmpty()) statement.setString(index++, "%" + apellidos.trim() + "%");
            if (fechaNacimiento != null) {
                statement.setTimestamp(index++, Timestamp.valueOf(fechaNacimiento.atStartOfDay()));
                statement.setTimestamp(index++, Timestamp.valueOf(fechaNacimiento.plusDays(1).atStartOfDay()));
            }
            statement.setInt(index++, limite);
            statement.setInt(index, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) usuarios.add(mapearUsuario(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo buscar usuarios por filtro.", e);}
        return usuarios;
    }

    @Override
    public List<Usuario> listarPorSeguimiento(int idUsuario, boolean seguidos, int limite, int pagina) {
        String idRelacionado = seguidos ? "id_seguido" : "id_seguidor";
        String idOrigen = seguidos ? "id_seguidor" : "id_seguido";
        String sql = "SELECT U.* FROM USUARIO U INNER JOIN SEGUIMIENTO S ON U.id = S." + idRelacionado + " " +
                "INNER JOIN USUARIO O ON O.id = S." + idOrigen + " " +
                "WHERE S." + idOrigen + " = ? AND U.activo = TRUE AND O.activo = TRUE " +
                "ORDER BY S.fecha_creacion DESC, S." + idRelacionado + " DESC LIMIT ? OFFSET ?";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.setInt(2, limite);
            statement.setInt(3, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) usuarios.add(mapearUsuario(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudieron listar los usuarios relacionados.", e);}
        return usuarios;
    }

    @Override
    public List<Usuario> listarTodos(int limite, int pagina) {
        String sql = "SELECT * FROM USUARIO ORDER BY id LIMIT ? OFFSET ?";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, limite);
            statement.setInt(2, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) usuarios.add(mapearUsuario(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar todos los usuarios.", e);}
        return usuarios;
    }

    @Override
    public List<Usuario> listarMejores(int limite, LocalDate fechaInicio) {
        String sql = "SELECT U.* " +
                "FROM USUARIO U INNER JOIN (SELECT id_usuario, SUM(total) AS total_periodo, SUM(cantidad_items) AS " +
                "cantidad_periodo FROM PEDIDO WHERE fecha_creacion >= ? AND activo = TRUE GROUP BY id_usuario) V ON U.id = V.id_usuario " +
                "ORDER BY V.total_periodo DESC, V.cantidad_periodo DESC, U.tiempo_total DESC LIMIT ?";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay()));
            statement.setInt(2, limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) usuarios.add(mapearUsuario(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los mejores usuarios.", e);}
        return usuarios;
    }

    private Usuario mapearUsuario(ResultSet resultSet) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id"));
        usuario.setEmail(resultSet.getString("email"));
        usuario.setContrasenia(resultSet.getString("contrasenia"));
        usuario.setNombre(resultSet.getString("nombre"));
        usuario.setApellidos(resultSet.getString("apellidos"));
        usuario.setFechaNacimiento(resultSet.getTimestamp("fecha_nacimiento").toLocalDateTime());
        usuario.setActivo(resultSet.getBoolean("activo"));
        usuario.setRol(Rol.valueOf(resultSet.getString("rol")));
        usuario.setTiempoTotal(Duration.ofSeconds(resultSet.getLong("tiempo_total")));
        usuario.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        usuario.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return usuario;
    }
}
