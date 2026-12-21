package me.DAO.catalogo;

import me.DAO.CrudDAO;
import me.Model.catalogo.Resena;

import java.util.List;

public interface ResenaDAO extends CrudDAO<Resena, Integer> {
    List<Resena> listarPorLibro(int idLibro, int limite, int pagina);
    List<Resena> listarPorUsuario(int idUsuario, int limite, int pagina);
}

