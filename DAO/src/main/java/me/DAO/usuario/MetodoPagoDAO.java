package me.DAO.usuario;

import me.DAO.CrudDAO;
import me.Model.usuario.MetodoPago;

import java.util.List;

public interface MetodoPagoDAO extends CrudDAO<MetodoPago, Integer> {
    List<MetodoPago> listarPorUsuario(int idUsuario);
}

