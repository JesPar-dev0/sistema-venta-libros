package me.Business.usuario;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.usuario.SeguimientoDAO;
import me.DAO.usuario.SeguimientoDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.usuario.Seguimiento;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class SeguimientoBusiness {
    private final SeguimientoDAO seguimientoDAO;
    private final UsuarioDAO usuarioDAO;

    public SeguimientoBusiness() {
        this(new SeguimientoDAOImpl(), new UsuarioDAOImpl());
    }

    public SeguimientoBusiness(SeguimientoDAO seguimientoDAO, UsuarioDAO usuarioDAO) {
        this.seguimientoDAO = seguimientoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public Seguimiento seguir(int idUsuario, int idSeguido) {
        return OperacionBusiness.ejecutar("No se pudo seguir al usuario.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            AccesoBusiness.usuarioActivo(usuarioDAO, idSeguido);
            Validaciones.requerir(idUsuario != idSeguido, "No puedes seguirte a ti mismo.");
            Seguimiento existente = seguimientoDAO.obtener(idUsuario, idSeguido);
            if (existente != null) return referencias(existente);
            Seguimiento seguimiento = new Seguimiento();
            seguimiento.setSeguidor(referencia(idUsuario));
            seguimiento.setSeguido(referencia(idSeguido));
            seguimiento.setUsuarioCreacion(usuario.getEmail());
            seguimiento.setFechaCreacion(LocalDateTime.now());
            seguimientoDAO.insertar(seguimiento);
            return seguimiento;
        });
    }

    public void dejarDeSeguir(int idUsuario, int idSeguido) {
        OperacionBusiness.ejecutar("No se pudo dejar de seguir al usuario.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Validaciones.id(idSeguido, "El usuario seguido");
            Seguimiento seguimiento = seguimientoDAO.obtener(idUsuario, idSeguido);
            if (seguimiento != null) seguimientoDAO.eliminar(seguimiento.getId());
        });
    }

    public List<PerfilUsuario> listarPorSeguimiento(int idUsuario, boolean seguidos, int limite, int pagina) {
        return OperacionBusiness.ejecutar("No se pudieron consultar los usuarios relacionados.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Validaciones.paginacion(limite, pagina);
            return usuarioDAO.listarPorSeguimiento(idUsuario, seguidos, limite, pagina).stream()
                    .map(PerfilUsuario::new).toList();
        });
    }

    private Seguimiento referencias(Seguimiento original) {
        return new Seguimiento(original.getId(), referencia(original.getSeguidor().getId()),
                referencia(original.getSeguido().getId()), original.getUsuarioCreacion(), original.getFechaCreacion());
    }

    private Usuario referencia(int idUsuario) {
        Usuario usuario = new Usuario();
        usuario.setId(idUsuario);
        return usuario;
    }
}
