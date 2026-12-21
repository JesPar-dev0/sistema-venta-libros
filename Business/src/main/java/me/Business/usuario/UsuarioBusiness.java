package me.Business.usuario;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.Business.excepcion.AutorizacionException;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.usuario.Rol;
import me.Model.usuario.Usuario;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public class UsuarioBusiness {
    private final UsuarioDAO usuarioDAO;

    public UsuarioBusiness() {
        this(new UsuarioDAOImpl());
    }

    public UsuarioBusiness(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario registrar(Usuario datos) {
        return OperacionBusiness.ejecutar("No se pudo registrar el usuario.", () -> {
            Usuario usuario = prepararRegistro(datos);
            Usuario existente = usuarioDAO.obtenerPorEmail(usuario.getEmail());
            if (existente != null) {
                Validaciones.requerir(!existente.isActivo(), "El correo ya está registrado.");
                comprobarContrasenia(datos.getContrasenia(), existente);
                usuarioDAO.reactivar(existente.getId());
                existente.setActivo(true);
                return sinContrasenia(existente);
            }
            usuario.setRol(Rol.CLIENTE);
            usuario.setUsuarioCreacion(usuario.getEmail());
            usuario.setContrasenia(Contrasenias.generar(datos.getContrasenia()));
            usuarioDAO.insertar(usuario);
            return sinContrasenia(usuario);
        });
    }

    public Usuario registrarAdministrador(int idAdministrador, Usuario datos) {
        return OperacionBusiness.ejecutar("No se pudo registrar el administrador.", () -> {
            Usuario administrador = AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Usuario usuario = prepararRegistro(datos);
            Validaciones.requerir(usuarioDAO.obtenerPorEmail(usuario.getEmail()) == null,
                    "El correo ya está registrado.");
            usuario.setRol(Rol.ADMIN);
            usuario.setUsuarioCreacion(administrador.getEmail());
            usuario.setContrasenia(Contrasenias.generar(datos.getContrasenia()));
            usuarioDAO.insertar(usuario);
            return sinContrasenia(usuario);
        });
    }

    public SesionUsuario autenticar(String email, String contrasenia) {
        return OperacionBusiness.ejecutar("No se pudo iniciar sesión.", () -> {
            Usuario usuario = usuarioDAO.obtenerPorEmail(validarEmail(email));
            if (usuario == null || !usuario.isActivo()) throw new AutorizacionException("Credenciales incorrectas.");
            comprobarContrasenia(contrasenia, usuario);
            return new SesionUsuario(usuario);
        });
    }

    public void cerrarSesion(SesionUsuario sesion) {
        Validaciones.requerir(sesion != null, "La sesión es obligatoria.");
        synchronized (sesion) {
            if (sesion.isCerrada()) return;
            OperacionBusiness.ejecutar("No se pudo cerrar la sesión.", () ->
                    usuarioDAO.actualizarTiempoTotal(sesion.getUsuario().getId(), sesion.duracion()));
            sesion.cerrar();
        }
    }

    public Usuario leer(int idUsuario) {
        return OperacionBusiness.ejecutar("No se pudo consultar el perfil.", () ->
                sinContrasenia(AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario)));
    }

    public Usuario modificarPerfil(int idUsuario, Usuario datos) {
        return OperacionBusiness.ejecutar("No se pudo modificar el perfil.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            validarDatosPersonales(datos);
            usuario.setNombre(datos.getNombre().trim());
            usuario.setApellidos(datos.getApellidos().trim());
            usuario.setFechaNacimiento(datos.getFechaNacimiento());
            usuarioDAO.modificar(usuario);
            return sinContrasenia(usuario);
        });
    }

    public void cambiarContrasenia(int idUsuario, String contraseniaActual, String contraseniaNueva) {
        OperacionBusiness.ejecutar("No se pudo cambiar la contraseña.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            comprobarContrasenia(contraseniaActual, usuario);
            validarContrasenia(contraseniaNueva);
            usuario.setContrasenia(Contrasenias.generar(contraseniaNueva));
            usuarioDAO.modificar(usuario);
        });
    }

    public void eliminar(int idUsuario, String contrasenia) {
        OperacionBusiness.ejecutar("No se pudo desactivar la cuenta.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            comprobarContrasenia(contrasenia, usuario);
            usuarioDAO.eliminar(usuario.getId());
        });
    }

    public List<PerfilUsuario> buscarPorFiltro(int idUsuario, String nombre, String apellidos,
                                               LocalDate fechaNacimiento, int limite, int pagina) {
        return OperacionBusiness.ejecutar("No se pudo buscar usuarios.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Validaciones.paginacion(limite, pagina);
            return usuarioDAO.buscarPorFiltro(nombre, apellidos, fechaNacimiento, limite, pagina).stream()
                    .map(PerfilUsuario::new).toList();
        });
    }

    private Usuario prepararRegistro(Usuario datos) {
        validarDatosPersonales(datos);
        validarContrasenia(datos.getContrasenia());
        Usuario usuario = new Usuario();
        usuario.setEmail(validarEmail(datos.getEmail()));
        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setFechaNacimiento(datos.getFechaNacimiento());
        usuario.setActivo(true);
        usuario.setTiempoTotal(Duration.ZERO);
        usuario.setFechaCreacion(LocalDateTime.now());
        return usuario;
    }

    private void validarDatosPersonales(Usuario usuario) {
        Validaciones.requerir(usuario != null, "El usuario es obligatorio.");
        Validaciones.texto(usuario.getNombre(), "El nombre", 100);
        Validaciones.texto(usuario.getApellidos(), "Los apellidos", 150);
        Validaciones.requerir(usuario.getFechaNacimiento() != null &&
                !usuario.getFechaNacimiento().toLocalDate().isAfter(LocalDate.now()),
                "La fecha de nacimiento es obligatoria y no puede ser futura.");
    }

    private String validarEmail(String email) {
        String normalizado = Validaciones.texto(email, "El correo", 254).toLowerCase(Locale.ROOT);
        Validaciones.requerir(normalizado.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "El correo no es válido.");
        return normalizado;
    }

    private void validarContrasenia(String contrasenia) {
        Validaciones.requerir(contrasenia != null && contrasenia.length() >= 8 && contrasenia.length() <= 128 &&
                !contrasenia.isBlank(), "La contraseña debe tener entre 8 y 128 caracteres.");
    }

    private void comprobarContrasenia(String contrasenia, Usuario usuario) {
        if (!Contrasenias.verificar(contrasenia, usuario.getContrasenia())) {
            throw new AutorizacionException("Credenciales incorrectas.");
        }
    }

    static Usuario sinContrasenia(Usuario original) {
        Usuario usuario = new Usuario();
        usuario.setId(original.getId());
        usuario.setEmail(original.getEmail());
        usuario.setNombre(original.getNombre());
        usuario.setApellidos(original.getApellidos());
        usuario.setFechaNacimiento(original.getFechaNacimiento());
        usuario.setRol(original.getRol());
        usuario.setActivo(original.isActivo());
        usuario.setTiempoTotal(original.getTiempoTotal());
        usuario.setUsuarioCreacion(original.getUsuarioCreacion());
        usuario.setFechaCreacion(original.getFechaCreacion());
        return usuario;
    }
}
