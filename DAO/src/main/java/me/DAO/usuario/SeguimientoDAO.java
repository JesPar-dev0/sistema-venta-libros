package me.DAO.usuario;

import me.DAO.CrudDAO;
import me.Model.usuario.Seguimiento;

public interface SeguimientoDAO extends CrudDAO<Seguimiento, Integer> {
    Seguimiento obtener(int idSeguidor, int idSeguido);
}
