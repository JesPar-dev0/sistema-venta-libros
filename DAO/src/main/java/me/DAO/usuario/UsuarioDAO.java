package me.DAO.usuario;

import me.DAO.CrudDAO;
import me.Model.usuario.Usuario;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public interface UsuarioDAO extends CrudDAO<Usuario, Integer> {
    void reactivar(int idUsuario);
    void actualizarTiempoTotal(int idUsuario, Duration tiempoSesion);
    Usuario obtenerPorEmail(String email);
    List<Usuario> buscarPorFiltro(String nombre, String apellidos, LocalDate fechaNacimiento, int limite, int pagina);
    List<Usuario> listarPorSeguimiento(int idUsuario, boolean seguidos, int limite, int pagina);
    List<Usuario> listarTodos(int limite, int pagina);
    List<Usuario> listarMejores(int limite, LocalDate fechaInicial);
}

