package me.DAO.catalogo;

import me.DAO.CrudDAO;
import me.Model.catalogo.LibroGuardado;

public interface LibroGuardadoDAO extends CrudDAO<LibroGuardado, Integer> {
    LibroGuardado obtener(int idUsuario, int idLibro, boolean favorito);
}
