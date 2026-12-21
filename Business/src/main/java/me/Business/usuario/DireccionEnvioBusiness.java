package me.Business.usuario;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.usuario.DireccionEnvioDAO;
import me.DAO.usuario.DireccionEnvioDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class DireccionEnvioBusiness {
    private final DireccionEnvioDAO direccionEnvioDAO;
    private final UsuarioDAO usuarioDAO;

    public DireccionEnvioBusiness() {
        this(new DireccionEnvioDAOImpl(), new UsuarioDAOImpl());
    }

    public DireccionEnvioBusiness(DireccionEnvioDAO direccionEnvioDAO, UsuarioDAO usuarioDAO) {
        this.direccionEnvioDAO = direccionEnvioDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public DireccionEnvio insertar(int idUsuario, DireccionEnvio datos) {
        return OperacionBusiness.ejecutar("No se pudo registrar la dirección.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            DireccionEnvio direccion = preparar(datos);
            direccion.setUsuario(referencia(usuario.getId()));
            direccion.setUsuarioCreacion(usuario.getEmail());
            direccion.setFechaCreacion(LocalDateTime.now());
            direccionEnvioDAO.insertar(direccion);
            return direccion;
        });
    }

    public DireccionEnvio modificar(int idUsuario, int idDireccion, DireccionEnvio datos) {
        return OperacionBusiness.ejecutar("No se pudo modificar la dirección.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            DireccionEnvio existente = propia(idUsuario, idDireccion);
            DireccionEnvio direccion = preparar(datos);
            direccion.setId(existente.getId());
            direccion.setUsuario(referencia(idUsuario));
            direccion.setUsuarioCreacion(existente.getUsuarioCreacion());
            direccion.setFechaCreacion(existente.getFechaCreacion());
            direccionEnvioDAO.modificar(direccion);
            return direccion;
        });
    }

    public DireccionEnvio leer(int idUsuario, int idDireccion) {
        return OperacionBusiness.ejecutar("No se pudo consultar la dirección.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            DireccionEnvio direccion = propia(idUsuario, idDireccion);
            direccion.setUsuario(referencia(idUsuario));
            return direccion;
        });
    }

    public void eliminar(int idUsuario, int idDireccion) {
        OperacionBusiness.ejecutar("No se pudo eliminar la dirección.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            direccionEnvioDAO.eliminar(propia(idUsuario, idDireccion).getId());
        });
    }

    public List<DireccionEnvio> listarPorUsuario(int idUsuario) {
        return OperacionBusiness.ejecutar("No se pudieron listar las direcciones.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            List<DireccionEnvio> direcciones = direccionEnvioDAO.listarPorUsuario(idUsuario);
            for (DireccionEnvio direccion : direcciones) direccion.setUsuario(referencia(idUsuario));
            return direcciones;
        });
    }

    private DireccionEnvio propia(int idUsuario, int idDireccion) {
        Validaciones.id(idDireccion, "La dirección");
        DireccionEnvio direccion = direccionEnvioDAO.leer(idDireccion);
        Validaciones.requerir(direccion != null && direccion.isActivo(), "La dirección no está disponible.");
        Validaciones.requerir(direccion.getUsuario() != null, "La dirección no tiene un propietario.");
        AccesoBusiness.propietario(direccion.getUsuario().getId(), idUsuario);
        return direccion;
    }

    private DireccionEnvio preparar(DireccionEnvio datos) {
        Validaciones.requerir(datos != null, "La dirección es obligatoria.");
        DireccionEnvio direccion = new DireccionEnvio();
        direccion.setCalle(Validaciones.texto(datos.getCalle(), "La calle", 255));
        direccion.setDistrito(Validaciones.texto(datos.getDistrito(), "El distrito", 100));
        direccion.setCiudad(Validaciones.texto(datos.getCiudad(), "La ciudad", 100));
        Validaciones.requerir(datos.getReferencia() == null || datos.getReferencia().length() <= 255,
                "La referencia no puede superar los 255 caracteres.");
        direccion.setReferencia(datos.getReferencia() == null ? null : datos.getReferencia().trim());
        return direccion;
    }

    private Usuario referencia(int idUsuario) {
        Usuario usuario = new Usuario();
        usuario.setId(idUsuario);
        return usuario;
    }
}
