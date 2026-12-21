package me.DAO.venta;

import me.DAO.CrudDAO;
import me.Model.venta.EstadoPedido;
import me.Model.venta.Pedido;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface PedidoDAO extends CrudDAO<Pedido, Integer> {
    void actualizarEstado(int idPedido, EstadoPedido estado);
    List<Pedido> listarPorUsuario(int idUsuario, int limite, int pagina);
    List<Pedido> listarPorPeriodo(LocalDate fechaInicio, LocalDate fechaFin);
    Map<Integer, Set<Integer>> obtenerMatrizComprasUsuarios();
}

