package me.DAO;

public interface CrudDAO<T, ID> {
    void insertar(T objeto);
    void modificar(T objeto);
    T leer(ID id);
    void eliminar(ID id);
}
