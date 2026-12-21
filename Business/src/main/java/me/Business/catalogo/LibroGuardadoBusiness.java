package me.Business.catalogo;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.Business.excepcion.AutorizacionException;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.catalogo.LibroGuardadoDAO;
import me.DAO.catalogo.LibroGuardadoDAOImpl;
import me.DAO.usuario.SeguimientoDAO;
import me.DAO.usuario.SeguimientoDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.catalogo.Libro;
import me.Model.catalogo.LibroGuardado;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class LibroGuardadoBusiness {
    private final LibroGuardadoDAO libroGuardadoDAO;
    private final LibroDAO libroDAO;
    private final UsuarioDAO usuarioDAO;
    private final SeguimientoDAO seguimientoDAO;

    public LibroGuardadoBusiness() {
        this(new LibroGuardadoDAOImpl(), new LibroDAOImpl(), new UsuarioDAOImpl(), new SeguimientoDAOImpl());
    }

    public LibroGuardadoBusiness(LibroGuardadoDAO libroGuardadoDAO, LibroDAO libroDAO,
                                UsuarioDAO usuarioDAO, SeguimientoDAO seguimientoDAO) {
        this.libroGuardadoDAO = libroGuardadoDAO;
        this.libroDAO = libroDAO;
        this.usuarioDAO = usuarioDAO;
        this.seguimientoDAO = seguimientoDAO;
    }

    public LibroGuardado guardar(int idUsuario, int idLibro, boolean favorito) {
        Validaciones.id(idLibro, "libro");
        return OperacionBusiness.ejecutar("No se pudo guardar el libro.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            return guardarLibro(usuario, idLibro, favorito);
        });
    }

    public void quitar(int idUsuario, int idLibro, boolean favorito) {
        Validaciones.id(idLibro, "libro");
        OperacionBusiness.ejecutar("No se pudo quitar el libro de la lista.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            LibroGuardado guardado = libroGuardadoDAO.obtener(idUsuario, idLibro, favorito);
            if (guardado != null) libroGuardadoDAO.eliminar(guardado.getId());
        });
    }

    public void eliminar(int idUsuario, int idLibroGuardado) {
        Validaciones.id(idLibroGuardado, "libro guardado");
        OperacionBusiness.ejecutar("No se pudo eliminar el libro guardado.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            LibroGuardado guardado = libroGuardadoDAO.leer(idLibroGuardado);
            Validaciones.requerir(guardado != null, "El libro guardado no existe.");
            AccesoBusiness.propietario(guardado.getUsuario().getId(), idUsuario);
            libroGuardadoDAO.eliminar(idLibroGuardado);
        });
    }

    public List<Libro> listarPorUsuario(int idSolicitante, int idUsuario, boolean favoritos, int limite, int pagina) {
        Validaciones.paginacion(limite, pagina);
        return OperacionBusiness.ejecutar("No se pudo consultar los libros guardados.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idSolicitante);
            verificarAcceso(idSolicitante, idUsuario);
            return libroDAO.listarPorUsuario(idUsuario, favoritos, limite, pagina);
        });
    }

    public LibroGuardado copiar(int idUsuario, int idUsuarioSeguido, int idLibro,
                               boolean favoritoOrigen, boolean favoritoDestino) {
        Validaciones.id(idLibro, "libro");
        return OperacionBusiness.ejecutar("No se pudo agregar el libro a tu lista.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            verificarAcceso(idUsuario, idUsuarioSeguido);
            Validaciones.requerir(libroGuardadoDAO.obtener(idUsuarioSeguido, idLibro, favoritoOrigen) != null,
                    "El libro no está en la lista indicada.");
            return guardarLibro(usuario, idLibro, favoritoDestino);
        });
    }

    private void verificarAcceso(int idSolicitante, int idUsuario) {
        if (idSolicitante == idUsuario) return;
        AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
        if (seguimientoDAO.obtener(idSolicitante, idUsuario) == null)
            throw new AutorizacionException("Debes seguir al usuario para consultar sus listas.");
    }

    private LibroGuardado guardarLibro(Usuario usuario, int idLibro, boolean favorito) {
        Libro libro = libroDAO.leer(idLibro);
        Validaciones.requerir(libro != null && libro.isActivo(), "El libro no está disponible.");
        LibroGuardado existente = libroGuardadoDAO.obtener(usuario.getId(), idLibro, favorito);
        if (existente != null) return existente;
        Usuario referencia = new Usuario();
        referencia.setId(usuario.getId());
        LibroGuardado guardado = new LibroGuardado(0, referencia, libro, favorito,
                usuario.getEmail(), LocalDateTime.now());
        libroGuardadoDAO.insertar(guardado);
        return guardado;
    }
}
