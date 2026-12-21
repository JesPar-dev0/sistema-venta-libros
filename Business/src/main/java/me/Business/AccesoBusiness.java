package me.Business;

import me.Business.excepcion.AutorizacionException;
import me.DAO.usuario.UsuarioDAO;
import me.Model.usuario.Rol;
import me.Model.usuario.Usuario;

public final class AccesoBusiness {
    private AccesoBusiness() {
    }

    public static Usuario usuarioActivo(UsuarioDAO usuarioDAO, int idUsuario) {
        Validaciones.id(idUsuario, "El usuario");
        Usuario usuario = usuarioDAO.leer(idUsuario);
        if (usuario == null || !usuario.isActivo()) {
            throw new AutorizacionException("La cuenta no existe o está desactivada.");
        }
        return usuario;
    }

    public static Usuario administrador(UsuarioDAO usuarioDAO, int idUsuario) {
        Usuario usuario = usuarioActivo(usuarioDAO, idUsuario);
        if (usuario.getRol() != Rol.ADMIN) {
            throw new AutorizacionException("Esta operación requiere un administrador.");
        }
        return usuario;
    }

    public static void propietario(int idPropietario, int idUsuario) {
        if (idPropietario != idUsuario) {
            throw new AutorizacionException("El registro no pertenece al usuario.");
        }
    }
}
