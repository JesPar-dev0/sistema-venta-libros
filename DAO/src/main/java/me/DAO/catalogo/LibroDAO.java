package me.DAO.catalogo;

import me.DAO.CrudDAO;
import me.Model.catalogo.Libro;

import java.time.LocalDate;
import java.util.List;

public interface LibroDAO extends CrudDAO<Libro, Integer> {
    Libro leerParaActualizar(int idLibro);
    void reactivar(int idLibro);
    List<Libro> listarCatalogo(boolean activos, int limite, int pagina);
    List<Libro> buscarPorFiltro(String titulo, String autor, Integer idCategoria, Double precioMin,
                                Double precioMax, boolean activos, int limite, int pagina);
    List<Libro> listarPorUsuario(int idUsuario, boolean favoritos, int limite, int pagina);
    List<Libro> listarMejores(int cantidad, LocalDate fechaInicial);
    List<Libro> listarMasVendidos(int cantidad, LocalDate fechaInicial);
    void actualizarStock(int idLibro, int cantidad);
    boolean descontarStock(int idLibro, int cantidad);
    void cambiarPrecio(int idLibro, double nuevoPrecio);
}

