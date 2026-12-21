package me.DAO.venta;

import me.DBManager.TransactionContext;
import me.Model.catalogo.Libro;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Usuario;
import me.Model.venta.EstadoPedido;
import me.Model.venta.Item;
import me.Model.venta.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PedidoDAOImpl implements PedidoDAO {
    @Override
    public void insertar(Pedido pedido) {
        String pedidoSql = "INSERT INTO PEDIDO (id_usuario, total, cantidad_items, fecha_creacion, id_direccion_envio, " +
                "estado, codigo_seguimiento, fecha_entrega_estimada, activo, usuario_creacion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String itemPedidoSql = "INSERT INTO ITEM_PEDIDO (id_pedido, id_libro, cantidad, precio_unitario, sub_total, " +
                "usuario_creacion, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conexion = TransactionContext.getConnection();
            if (pedido.getFechaCreacion() == null) pedido.setFechaCreacion(LocalDateTime.now());
            try (PreparedStatement pedidoStatement = conexion.prepareStatement(pedidoSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement itemPedidoStatement = conexion.prepareStatement(itemPedidoSql,
                         Statement.RETURN_GENERATED_KEYS)) {
                pedidoStatement.setInt(1, pedido.getUsuario().getId());
                pedidoStatement.setDouble(2, pedido.getTotal());
                pedidoStatement.setInt(3, pedido.getCantidadTotalLibros());
                pedidoStatement.setTimestamp(4, Timestamp.valueOf(pedido.getFechaCreacion()));
                pedidoStatement.setInt(5, pedido.getDireccionEnvio().getId());
                pedidoStatement.setString(6, pedido.getEstado().name());
                pedidoStatement.setString(7, pedido.getCodigoSeguimiento());
                pedidoStatement.setTimestamp(8, Timestamp.valueOf(pedido.getFechaEntregaEstimada()));
                pedidoStatement.setBoolean(9, pedido.isActivo());
                pedidoStatement.setString(10, pedido.getUsuarioCreacion());
                pedidoStatement.executeUpdate();
                try (ResultSet keys = pedidoStatement.getGeneratedKeys()) {
                    if (keys.next()) pedido.setId(keys.getInt(1));
                }
                for (Item item : pedido.getItems()) {
                    itemPedidoStatement.setInt(1, pedido.getId());
                    itemPedidoStatement.setInt(2, item.getLibro().getId());
                    itemPedidoStatement.setInt(3, item.getCantidad());
                    itemPedidoStatement.setDouble(4, item.getPrecioUnitario());
                    itemPedidoStatement.setDouble(5, item.getSubTotal());
                    itemPedidoStatement.setString(6, item.getUsuarioCreacion());
                    if (item.getFechaCreacion() == null) item.setFechaCreacion(LocalDateTime.now());
                    itemPedidoStatement.setTimestamp(7, Timestamp.valueOf(item.getFechaCreacion()));
                    itemPedidoStatement.addBatch();
                }
                itemPedidoStatement.executeBatch();
                try (ResultSet keys = itemPedidoStatement.getGeneratedKeys()) {
                    for (Item item : pedido.getItems()) if (keys.next()) item.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo insertar el pedido.", e);}
    }

    @Override
    public void modificar(Pedido pedido) {
        String pedidoSql = "UPDATE PEDIDO SET id_usuario = ?, total = ?, cantidad_items = ?, " +
                "id_direccion_envio = ?, estado = ?, codigo_seguimiento = ?, fecha_entrega_estimada = ?, " +
                "activo = ? WHERE id = ?";
        String itemPedidoSql = "UPDATE ITEM_PEDIDO SET id_libro = ?, cantidad = ?, precio_unitario = ?, " +
                "sub_total = ? WHERE id = ? AND id_pedido = ?";
        try {
            Connection conexion = TransactionContext.getConnection();
            try (PreparedStatement pedidoStatement = conexion.prepareStatement(pedidoSql);
                 PreparedStatement itemPedidoStatement = conexion.prepareStatement(itemPedidoSql)) {
                pedidoStatement.setInt(1, pedido.getUsuario().getId());
                pedidoStatement.setDouble(2, pedido.getTotal());
                pedidoStatement.setInt(3, pedido.getCantidadTotalLibros());
                pedidoStatement.setInt(4, pedido.getDireccionEnvio().getId());
                pedidoStatement.setString(5, pedido.getEstado().name());
                pedidoStatement.setString(6, pedido.getCodigoSeguimiento());
                pedidoStatement.setTimestamp(7, Timestamp.valueOf(pedido.getFechaEntregaEstimada()));
                pedidoStatement.setBoolean(8, pedido.isActivo());
                pedidoStatement.setInt(9, pedido.getId());
                if (pedidoStatement.executeUpdate() == 0) throw new SQLException("El pedido no existe.");
                for (Item item : pedido.getItems()) {
                    itemPedidoStatement.setInt(1, item.getLibro().getId());
                    itemPedidoStatement.setInt(2, item.getCantidad());
                    itemPedidoStatement.setDouble(3, item.getPrecioUnitario());
                    itemPedidoStatement.setDouble(4, item.getSubTotal());
                    itemPedidoStatement.setInt(5, item.getId());
                    itemPedidoStatement.setInt(6, pedido.getId());
                    itemPedidoStatement.executeUpdate();
                }
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo modificar el pedido.", e);}
    }

    @Override
    public void eliminar(Integer idPedido) {
        String sql = "UPDATE PEDIDO SET activo = FALSE WHERE id = ?";
        try (PreparedStatement pedidoStatement = TransactionContext.getConnection().prepareStatement(sql)) {
            pedidoStatement.setInt(1, idPedido);
            pedidoStatement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo eliminar el pedido.", e);}
    }

    @Override
    public Pedido leer(Integer idPedido) {
        String sqlPedido = "SELECT * FROM PEDIDO WHERE id = ?";
        String sqlItems = "SELECT * FROM ITEM_PEDIDO WHERE id_pedido = ?";
        try (PreparedStatement pedidoStatement = TransactionContext.getConnection().prepareStatement(sqlPedido);
             PreparedStatement itemStatement = TransactionContext.getConnection().prepareStatement(sqlItems)) {
            pedidoStatement.setInt(1, idPedido);
            try (ResultSet pedidoResultSet = pedidoStatement.executeQuery()) {
                if (!pedidoResultSet.next()) return null;
                Pedido pedido = mapearPedidoCabecera(pedidoResultSet);
                itemStatement.setInt(1, idPedido);
                try (ResultSet itemsResultSet = itemStatement.executeQuery()) {
                    List<Item> items = new ArrayList<>();
                    while (itemsResultSet.next()) items.add(mapearItem(itemsResultSet));
                    pedido.setItems(items);
                }
                return pedido;
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo leer el pedido por id.", e);}
    }

    @Override
    public void actualizarEstado(int idPedido, EstadoPedido estado) {
        String sql = "UPDATE PEDIDO SET estado = ? WHERE id = ? AND activo = TRUE";
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql)) {
            statement.setString(1, estado.name());
            statement.setInt(2, idPedido);
            statement.executeUpdate();
        } catch (SQLException e) {throw new RuntimeException("No se pudo actualizar el estado del pedido.", e);}
    }

    @Override
    public List<Pedido> listarPorUsuario(int idUsuario, int limite, int pagina) {
        String sqlPedido = "SELECT * FROM PEDIDO WHERE id_usuario = ? AND activo = TRUE LIMIT ? OFFSET ?";
        String sqlItems = "SELECT * FROM ITEM_PEDIDO WHERE id_pedido = ?";
        List<Pedido> pedidos = new ArrayList<>();
        try (PreparedStatement pedidoStatement = TransactionContext.getConnection().prepareStatement(sqlPedido);
             PreparedStatement itemStatement = TransactionContext.getConnection().prepareStatement(sqlItems)) {
            pedidoStatement.setInt(1, idUsuario);
            pedidoStatement.setInt(2, limite);
            pedidoStatement.setInt(3, (pagina - 1) * limite);
            try (ResultSet pedidoResultSet = pedidoStatement.executeQuery()) {
                while (pedidoResultSet.next()) {
                    Pedido pedido = mapearPedidoCabecera(pedidoResultSet);
                    itemStatement.setInt(1, pedido.getId());
                    try (ResultSet itemsResultSet = itemStatement.executeQuery()) {
                        List<Item> items = new ArrayList<>();
                        while (itemsResultSet.next()) items.add(mapearItem(itemsResultSet));
                        pedido.setItems(items);
                    }
                    pedidos.add(pedido);
                }
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudo listar los pedidos del usuario.", e);}
        return pedidos;
    }

    @Override
    public List<Pedido> listarPorPeriodo(LocalDate fechaInicio, LocalDate fechaFin) {
        String sqlPedido = "SELECT P.* FROM PEDIDO P INNER JOIN PAGO PA ON PA.id_pedido = P.id " +
                "WHERE PA.fecha_pago >= ? AND PA.fecha_pago < ? AND P.activo = TRUE " +
                "ORDER BY PA.fecha_pago, P.id";
        String sqlItems = "SELECT * FROM ITEM_PEDIDO WHERE id_pedido = ?";
        List<Pedido> pedidos = new ArrayList<>();
        try (PreparedStatement pedidoStatement = TransactionContext.getConnection().prepareStatement(sqlPedido);
             PreparedStatement itemStatement = TransactionContext.getConnection().prepareStatement(sqlItems)) {
            pedidoStatement.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay()));
            pedidoStatement.setTimestamp(2, Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay()));
            try (ResultSet pedidoResultSet = pedidoStatement.executeQuery()) {
                while (pedidoResultSet.next()) {
                    Pedido pedido = mapearPedidoCabecera(pedidoResultSet);
                    itemStatement.setInt(1, pedido.getId());
                    try (ResultSet itemsResultSet = itemStatement.executeQuery()) {
                        List<Item> items = new ArrayList<>();
                        while (itemsResultSet.next()) items.add(mapearItem(itemsResultSet));
                        pedido.setItems(items);
                    }
                    pedidos.add(pedido);
                }
            }
        } catch (SQLException e) {throw new RuntimeException("No se pudieron listar los pedidos del período.", e);}
        return pedidos;
    }

    @Override
    public Map<Integer, Set<Integer>> obtenerMatrizComprasUsuarios() {
        String sql = "SELECT DISTINCT P.id_usuario, IP.id_libro FROM PEDIDO P INNER JOIN ITEM_PEDIDO IP ON " +
                "P.id = IP.id_pedido WHERE P.activo = TRUE";
        Map<Integer, Set<Integer>> matriz = new HashMap<>();
        try (PreparedStatement statement = TransactionContext.getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int idUsuario = resultSet.getInt("id_usuario");
                int idLibro = resultSet.getInt("id_libro");
                matriz.computeIfAbsent(idUsuario, k -> new HashSet<>()).add(idLibro);
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo leer la matriz de compras de usuarios.", e);
        }
        return matriz;
    }

    private Pedido mapearPedidoCabecera(ResultSet resultSet) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setId(resultSet.getInt("id"));
        Usuario usuario = new Usuario();
        usuario.setId(resultSet.getInt("id_usuario"));
        pedido.setUsuario(usuario);
        DireccionEnvio direccion = new DireccionEnvio();
        direccion.setId(resultSet.getInt("id_direccion_envio"));
        pedido.setDireccionEnvio(direccion);
        pedido.setTotal(resultSet.getDouble("total"));
        pedido.setCantidadTotalLibros(resultSet.getInt("cantidad_items"));
        pedido.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        pedido.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        pedido.setActivo(resultSet.getBoolean("activo"));
        pedido.setEstado(EstadoPedido.valueOf(resultSet.getString("estado")));
        pedido.setCodigoSeguimiento(resultSet.getString("codigo_seguimiento"));
        pedido.setFechaEntregaEstimada(resultSet.getTimestamp("fecha_entrega_estimada").toLocalDateTime());
        return pedido;
    }

    private Item mapearItem(ResultSet resultSet) throws SQLException {
        Item item = new Item();
        item.setId(resultSet.getInt("id"));
        Libro libro = new Libro();
        libro.setId(resultSet.getInt("id_libro"));
        item.setLibro(libro);
        item.setCantidad(resultSet.getInt("cantidad"));
        item.setPrecioUnitario(resultSet.getDouble("precio_unitario"));
        item.setSubTotal(resultSet.getDouble("sub_total"));
        item.setUsuarioCreacion(resultSet.getString("usuario_creacion"));
        item.setFechaCreacion(resultSet.getTimestamp("fecha_creacion").toLocalDateTime());
        return item;
    }
}
