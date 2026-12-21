package me.DAO.venta;

import me.DAO.CrudDAO;
import me.Model.venta.Pago;

public interface PagoDAO extends CrudDAO<Pago, Integer> {
    Pago obtenerPorPedido(int idPedido);
}

