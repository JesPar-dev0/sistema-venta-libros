package me.DAO.catalogo;

import me.DBManager.TransactionContext;
import me.Model.catalogo.Categoria;
import me.Model.catalogo.Libro;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LibroDAOImpl implements LibroDAO {
    @Override
    public void insertar(Libro libro) {
        String sql = "INSERT INTO LIBRO (id_categoria, titulo, autor, isbn, sinopsis, editorial, proveedor, " +
                "anio_edicion, numero_paginas, peso, alto, ancho, saga, numero_tomo, precio_base, stock_fisico, " +
                "activo, usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, libro.getCategoria().getId());
            statement.setString(2, libro.getTitulo());
            statement.setString(3, libro.getAutor());
            statement.setString(4, libro.getIsbn());
            statement.setString(5, libro.getSinopsis());
            statement.setString(6, libro.getEditorial());
            statement.setString(7, libro.getProveedor());
            statement.setInt(8, libro.getAnioEdicion());
            statement.setInt(9, libro.getNumeroPaginas());
            if (libro.getPeso() == null) statement.setNull(10, java.sql.Types.DOUBLE);
            else statement.setDouble(10, libro.getPeso());
            if (libro.getAlto() == null) statement.setNull(11, java.sql.Types.DOUBLE);
            else statement.setDouble(11, libro.getAlto());
            if (libro.getAncho() == null) statement.setNull(12, java.sql.Types.DOUBLE);
            else statement.setDouble(12, libro.getAncho());
            if (libro.getSaga() == null) statement.setNull(13, java.sql.Types.VARCHAR);
            else statement.setString(13, libro.getSaga());
            if (libro.getNumeroTomo() == null) statement.setNull(14, java.sql.Types.INTEGER);
            else statement.setInt(14, libro.getNumeroTomo());
            statement.setDouble(15, libro.getPrecioBase());
            statement.setInt(16, libro.getStockFisico());
            statement.setBoolean(17, libro.isActivo());
            statement.setString(18, libro.getUsuarioCreacion());
            if (libro.getFechaCreacion() == null) libro.setFechaCreacion(LocalDateTime.now());
            statement.setTimestamp(19, Timestamp.valueOf(libro.getFechaCreacion()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) libro.setId(keys.getInt(1));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar el libro.", e);}
    }

    @Override
    public void modificar(Libro libro) {
        String sql = "UPDATE LIBRO SET id_categoria = ?, titulo = ?, autor = ?, isbn = ?, sinopsis = ?, " +
                "editorial = ?, proveedor = ?, anio_edicion = ?, numero_paginas = ?, peso = ?, alto = ?, ancho = ?, " +
                "saga = ?, numero_tomo = ?, precio_base = ?, stock_fisico = ?, activo = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, libro.getCategoria().getId());
            statement.setString(2, libro.getTitulo());
            statement.setString(3, libro.getAutor());
            statement.setString(4, libro.getIsbn());
            statement.setString(5, libro.getSinopsis());
            statement.setString(6, libro.getEditorial());
            statement.setString(7, libro.getProveedor());
            statement.setInt(8, libro.getAnioEdicion());
            statement.setInt(9, libro.getNumeroPaginas());
            if (libro.getPeso() == null) statement.setNull(10, java.sql.Types.DOUBLE);
            else statement.setDouble(10, libro.getPeso());
            if (libro.getAlto() == null) statement.setNull(11, java.sql.Types.DOUBLE);
            else statement.setDouble(11, libro.getAlto());
            if (libro.getAncho() == null) statement.setNull(12, java.sql.Types.DOUBLE);
            else statement.setDouble(12, libro.getAncho());
            if (libro.getSaga() == null) statement.setNull(13, java.sql.Types.VARCHAR);
            else statement.setString(13, libro.getSaga());
            if (libro.getNumeroTomo() == null) statement.setNull(14, java.sql.Types.INTEGER);
            else statement.setInt(14, libro.getNumeroTomo());
            statement.setDouble(15, libro.getPrecioBase());
            statement.setInt(16, libro.getStockFisico());
            statement.setBoolean(17, libro.isActivo());
            statement.setInt(18, libro.getId());
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el libro.", e);}
    }

    @Override
    public void eliminar(Integer idLibro) {
        String sql = "UPDATE LIBRO SET activo = FALSE WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idLibro);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar el libro.", e);}
    }

    @Override
    public void reactivar(int idLibro) {
        String sql = "UPDATE LIBRO SET activo = TRUE WHERE id = ? AND activo = FALSE";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idLibro);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo reactivar el libro.", e);}
    }

    @Override
    public List<Libro> listarCatalogo(boolean activos, int limite, int pagina) {
        String sql = "SELECT * FROM LIBRO WHERE activo = ? LIMIT ? OFFSET ?";
        List<Libro> libros = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setBoolean(1, activos);
            statement.setInt(2, limite);
            statement.setInt(3, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) libros.add(mapearLibro(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar el catálogo.", e);}
        return libros;
    }

    @Override
    public List<Libro> buscarPorFiltro(String titulo, String autor, Integer idCategoria, Double precioMin,
                                      Double precioMax, boolean activos, int limite, int pagina) {
        StringBuilder sql = new StringBuilder("SELECT * FROM LIBRO WHERE activo = ? ");
        if (titulo != null && !titulo.trim().isEmpty()) sql.append("AND titulo LIKE ? ");
        if (autor != null && !autor.trim().isEmpty()) sql.append("AND autor LIKE ? ");
        if (idCategoria != null) sql.append("AND id_categoria = ? ");
        if (precioMin != null) sql.append("AND precio_base >= ? ");
        if (precioMax != null) sql.append("AND precio_base <= ? ");
        sql.append("LIMIT ? OFFSET ?");
        List<Libro> libros = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql.toString())) {
            int index = 1;
            statement.setBoolean(index++, activos);
            if (titulo != null && !titulo.trim().isEmpty()) statement.setString(index++, "%" + titulo + "%");
            if (autor != null && !autor.trim().isEmpty()) statement.setString(index++, "%" + autor + "%");
            if (idCategoria != null) statement.setInt(index++, idCategoria);
            if (precioMin != null) statement.setDouble(index++, precioMin);
            if (precioMax != null) statement.setDouble(index++, precioMax);
            statement.setInt(index++, limite);
            statement.setInt(index, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) libros.add(mapearLibro(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo buscar libros por filtro.", e);}
        return libros;
    }

    @Override
    public List<Libro> listarPorUsuario(int idUsuario, boolean favoritos, int limite, int pagina) {
        String sql = "SELECT L.* FROM LIBRO L INNER JOIN LIBRO_GUARDADO LG ON L.id = LG.id_libro " +
                "INNER JOIN USUARIO U ON U.id = LG.id_usuario WHERE LG.id_usuario = ? " +
                "AND LG.tipo_lista = ? AND U.activo = TRUE AND L.activo = TRUE " +
                "ORDER BY LG.fecha_creacion DESC, LG.id DESC LIMIT ? OFFSET ?";
        List<Libro> libros = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            statement.setString(2, favoritos ? "FAVORITO" : "DESEADO");
            statement.setInt(3, limite);
            statement.setInt(4, (pagina - 1) * limite);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) libros.add(mapearLibro(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los libros guardados del usuario.", e);}
        return libros;
    }

    @Override
    public Libro leer(Integer idLibro) {
        String sql = "SELECT * FROM LIBRO WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idLibro);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearLibro(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el libro por id.", e);}
        return null;
    }

    @Override
    public Libro leerParaActualizar(int idLibro) {
        String sql = "SELECT * FROM LIBRO WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, idLibro);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) return mapearLibro(resultSet);
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo bloquear el libro para actualizarlo.", e);}
        return null;
    }

    @Override
    public List<Libro> listarMejores(int cantidad, LocalDate fechaInicial) {
        String sql = "SELECT L.* FROM LIBRO L INNER JOIN (SELECT IP.id_libro, SUM(IP.cantidad) AS " +
                "cantidad_periodo, SUM(IP.sub_total) AS total_periodo FROM ITEM_PEDIDO IP INNER JOIN PEDIDO P ON " +
                "P.id = IP.id_pedido WHERE P.fecha_creacion >= ? AND P.activo = TRUE GROUP BY IP.id_libro) V ON L.id = V.id_libro LEFT " +
                "JOIN (SELECT R.id_libro, AVG(R.puntuacion) AS promedio_periodo FROM RESENA R " +
                "WHERE R.fecha >= ? GROUP BY R.id_libro) R ON L.id = R.id_libro WHERE L.activo = TRUE " +
                "ORDER BY V.total_periodo DESC, V.cantidad_periodo DESC, COALESCE(R.promedio_periodo, 0.00) DESC LIMIT ?";
        List<Libro> libros = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(fechaInicial));
            statement.setDate(2, Date.valueOf(fechaInicial));
            statement.setInt(3, cantidad);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) libros.add(mapearLibro(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los libros con mejor rendimiento.", e);}
        return libros;
    }

    @Override
    public List<Libro> listarMasVendidos(int cantidad, LocalDate fechaInicial) {
        String sql = "SELECT L.* FROM LIBRO L INNER JOIN (SELECT IP.id_libro, SUM(IP.cantidad) AS cantidad " +
                "FROM ITEM_PEDIDO IP INNER JOIN PEDIDO P ON P.id = IP.id_pedido " +
                "INNER JOIN PAGO PG ON PG.id_pedido = P.id WHERE P.activo = TRUE AND P.fecha_creacion >= ? " +
                "GROUP BY IP.id_libro) V ON V.id_libro = L.id WHERE L.activo = TRUE " +
                "ORDER BY V.cantidad DESC, L.id ASC LIMIT ?";
        List<Libro> libros = new ArrayList<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(fechaInicial));
            statement.setInt(2, cantidad);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) libros.add(mapearLibro(resultSet));
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los libros más vendidos.", e);}
        return libros;
    }

    @Override
    public void actualizarStock(int idLibro, int cantidad) {
        String sql = "UPDATE LIBRO SET stock_fisico = stock_fisico + ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, cantidad);
            statement.setInt(2, idLibro);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo actualizar el stock del libro.", e);}
    }

    @Override
    public boolean descontarStock(int idLibro, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva.");
        String sql = "UPDATE LIBRO SET stock_fisico = stock_fisico - ? WHERE id = ? " +
                "AND activo = TRUE AND stock_fisico >= ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setInt(1, cantidad);
            statement.setInt(2, idLibro);
            statement.setInt(3, cantidad);
            return statement.executeUpdate() != 0;
        } catch (SQLException e) {throw new RuntimeException("No se pudo descontar stock del libro.", e);}
    }

    @Override
    public void cambiarPrecio(int idLibro, double nuevoPrecio) {
        String sql = "UPDATE LIBRO SET precio_base = ? WHERE id = ?";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setDouble(1, nuevoPrecio);
            statement.setInt(2, idLibro);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo cambiar el precio del libro.", e);}
    }

    private Libro mapearLibro(ResultSet resultSet) throws SQLException {
        Libro libro = new Libro();
        libro.setId(resultSet.getInt("id"));
        libro.setTitulo(resultSet.getString("titulo"));
        libro.setAutor(resultSet.getString("autor"));
        libro.setIsbn(resultSet.getString("isbn"));
        libro.setSinopsis(resultSet.getString("sinopsis"));
        libro.setEditorial(resultSet.getString("editorial"));
        libro.setProveedor(resultSet.getString("proveedor"));
        libro.setAnioEdicion(resultSet.getInt("anio_edicion"));
        libro.setNumeroPaginas(resultSet.getInt("numero_paginas"));
        double peso = resultSet.getDouble("peso");
        libro.setPeso(resultSet.wasNull() ? null : peso);
        double alto = resultSet.getDouble("alto");
        libro.setAlto(resultSet.wasNull() ? null : alto);
        double ancho = resultSet.getDouble("ancho");
        libro.setAncho(resultSet.wasNull() ? null : ancho);
        libro.setSaga(resultSet.getString("saga"));
        int numeroTomo = resultSet.getInt("numero_tomo");
        libro.setNumeroTomo(resultSet.wasNull() ? null : numeroTomo);
        libro.setPrecioBase(resultSet.getDouble("precio_base"));
        libro.setStockFisico(resultSet.getInt("stock_fisico"));
        libro.setActivo(resultSet.getBoolean("activo"));
        libro.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        libro.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        Categoria categoria = new Categoria();
        categoria.setId(resultSet.getInt("id_categoria"));
        libro.setCategoria(categoria);
        return libro;
    }
}

