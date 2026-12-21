package me.DAO.catalogo;

import me.DAO.CrudDAO;
import me.Model.catalogo.Categoria;

import java.util.List;

public interface CategoriaDAO extends CrudDAO<Categoria, Integer> {
    void reactivar(int idCategoria);
    List<Categoria> listarTodas(boolean activos);
}

