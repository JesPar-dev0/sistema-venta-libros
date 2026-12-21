package me.DAO.usuario;

import me.DAO.CrudDAO;
import me.Model.usuario.DireccionEnvio;

import java.util.List;

public interface DireccionEnvioDAO extends CrudDAO<DireccionEnvio, Integer> {
    List<DireccionEnvio> listarPorUsuario(int idUsuario);
}

