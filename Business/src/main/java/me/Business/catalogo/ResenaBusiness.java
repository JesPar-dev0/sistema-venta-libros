package me.Business.catalogo;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.catalogo.ResenaDAO;
import me.DAO.catalogo.ResenaDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.catalogo.Libro;
import me.Model.catalogo.Resena;
import me.Model.usuario.Rol;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class ResenaBusiness {
    private final ResenaDAO resenaDAO;
    private final LibroDAO libroDAO;
    private final UsuarioDAO usuarioDAO;

    public ResenaBusiness() {
        this(new ResenaDAOImpl(), new LibroDAOImpl(), new UsuarioDAOImpl());
    }

    public ResenaBusiness(ResenaDAO resenaDAO, LibroDAO libroDAO, UsuarioDAO usuarioDAO) {
        this.resenaDAO = resenaDAO;
        this.libroDAO = libroDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public List<Resena> listarPorLibro(int idLibro, int limite, int pagina) {
        Validaciones.id(idLibro, "libro");
        Validaciones.paginacion(limite, pagina);
        return OperacionBusiness.ejecutar("No se pudo consultar las reseñas.", () -> {
            libroActivo(idLibro);
            return resenaDAO.listarPorLibro(idLibro, limite, pagina);
        });
    }

    public List<Resena> listarPorUsuario(int idUsuario, int limite, int pagina) {
        Validaciones.paginacion(limite, pagina);
        return OperacionBusiness.ejecutar("No se pudo consultar las reseñas del usuario.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            return resenaDAO.listarPorUsuario(idUsuario, limite, pagina);
        });
    }

    public Resena insertar(int idUsuario, int idLibro, int puntuacion, String comentario) {
        Validaciones.id(idLibro, "libro");
        validarResena(puntuacion, comentario);
        return OperacionBusiness.ejecutar("No se pudo registrar la reseña; comprueba si ya reseñaste el libro.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Libro libro = libroActivo(idLibro);
            Resena resena = new Resena(0, puntuacion, comentario, libro, referenciaUsuario(usuario));
            resena.setUsuarioCreacion(usuario.getEmail());
            resena.setFechaCreacion(LocalDateTime.now());
            resena.setFecha(resena.getFechaCreacion());
            resenaDAO.insertar(resena);
            return resena;
        });
    }

    public void modificar(int idUsuario, int idResena, int puntuacion, String comentario) {
        Validaciones.id(idResena, "reseña");
        validarResena(puntuacion, comentario);
        OperacionBusiness.ejecutar("No se pudo modificar la reseña.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Resena resena = resenaDAO.leer(idResena);
            Validaciones.requerir(resena != null, "La reseña no existe.");
            AccesoBusiness.propietario(resena.getUsuario().getId(), idUsuario);
            libroActivo(resena.getLibro().getId());
            resena.setPuntuacion(puntuacion);
            resena.setComentario(comentario);
            resena.setFecha(LocalDateTime.now());
            resenaDAO.modificar(resena);
        });
    }

    public void eliminar(int idUsuario, int idResena) {
        Validaciones.id(idResena, "reseña");
        OperacionBusiness.ejecutar("No se pudo eliminar la reseña.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Resena resena = resenaDAO.leer(idResena);
            Validaciones.requerir(resena != null, "La reseña no existe.");
            if (usuario.getRol() != Rol.ADMIN) AccesoBusiness.propietario(resena.getUsuario().getId(), idUsuario);
            resenaDAO.eliminar(idResena);
        });
    }

    private Libro libroActivo(int idLibro) {
        Libro libro = libroDAO.leer(idLibro);
        Validaciones.requerir(libro != null && libro.isActivo(), "El libro no está disponible.");
        return libro;
    }

    private Usuario referenciaUsuario(Usuario usuario) {
        Usuario referencia = new Usuario();
        referencia.setId(usuario.getId());
        referencia.setNombre(usuario.getNombre());
        referencia.setApellidos(usuario.getApellidos());
        return referencia;
    }

    private void validarResena(int puntuacion, String comentario) {
        Validaciones.requerir(puntuacion >= 1 && puntuacion <= 5, "La puntuación debe estar entre 1 y 5.");
        Validaciones.requerir(comentario == null || comentario.length() <= 16000,
                "El comentario admite hasta 16000 caracteres.");
    }
}
