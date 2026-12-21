package me.Business.usuario;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.usuario.MetodoPagoDAO;
import me.DAO.usuario.MetodoPagoDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.usuario.BilleteraDigital;
import me.Model.usuario.MetodoPago;
import me.Model.usuario.TarjetaBancaria;
import me.Model.usuario.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class MetodoPagoBusiness {
    private final MetodoPagoDAO metodoPagoDAO;
    private final UsuarioDAO usuarioDAO;

    public MetodoPagoBusiness() {
        this(new MetodoPagoDAOImpl(), new UsuarioDAOImpl());
    }

    public MetodoPagoBusiness(MetodoPagoDAO metodoPagoDAO, UsuarioDAO usuarioDAO) {
        this.metodoPagoDAO = metodoPagoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public MetodoPago insertar(int idUsuario, MetodoPago datos) {
        return OperacionBusiness.ejecutar("No se pudo registrar el método de pago.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            MetodoPago metodo = prepararNuevo(datos);
            metodo.setUsuario(referencia(idUsuario));
            metodo.setUsuarioCreacion(usuario.getEmail());
            metodo.setFechaCreacion(LocalDateTime.now());
            metodoPagoDAO.insertar(metodo);
            return metodo;
        });
    }

    public MetodoPago modificar(int idUsuario, int idMetodoPago, MetodoPago datos) {
        return OperacionBusiness.ejecutar("No se pudo modificar el método de pago.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            MetodoPago existente = propio(idUsuario, idMetodoPago);
            MetodoPago metodo = prepararNuevo(datos);
            Validaciones.requerir(existente.getClass().equals(metodo.getClass()),
                    "No se puede cambiar el tipo de un método de pago registrado.");
            metodo.setId(existente.getId());
            metodo.setUsuario(referencia(idUsuario));
            metodo.setUsuarioCreacion(existente.getUsuarioCreacion());
            metodo.setFechaCreacion(existente.getFechaCreacion());
            metodoPagoDAO.modificar(metodo);
            return metodo;
        });
    }

    public MetodoPago leer(int idUsuario, int idMetodoPago) {
        return OperacionBusiness.ejecutar("No se pudo consultar el método de pago.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            MetodoPago metodo = propio(idUsuario, idMetodoPago);
            metodo.setUsuario(referencia(idUsuario));
            return metodo;
        });
    }

    public void eliminar(int idUsuario, int idMetodoPago) {
        OperacionBusiness.ejecutar("No se pudo eliminar el método de pago.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            metodoPagoDAO.eliminar(propio(idUsuario, idMetodoPago).getId());
        });
    }

    public List<MetodoPago> listarPorUsuario(int idUsuario) {
        return OperacionBusiness.ejecutar("No se pudieron listar los métodos de pago.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            List<MetodoPago> metodos = metodoPagoDAO.listarPorUsuario(idUsuario);
            for (MetodoPago metodo : metodos) metodo.setUsuario(referencia(idUsuario));
            return metodos;
        });
    }

    private MetodoPago propio(int idUsuario, int idMetodoPago) {
        Validaciones.id(idMetodoPago, "El método de pago");
        MetodoPago metodo = metodoPagoDAO.leer(idMetodoPago);
        Validaciones.requerir(metodo != null && metodo.isActivo(), "El método de pago no está disponible.");
        Validaciones.requerir(metodo.getUsuario() != null, "El método de pago no tiene un propietario.");
        AccesoBusiness.propietario(metodo.getUsuario().getId(), idUsuario);
        return metodo;
    }

    public static MetodoPago prepararNuevo(MetodoPago datos) {
        Validaciones.requerir(datos != null, "El método de pago es obligatorio.");
        MetodoPago metodo;
        if (datos instanceof TarjetaBancaria tarjeta) {
            Validaciones.requerir(tarjeta.getFechaVencimiento() != null &&
                    tarjeta.getFechaVencimiento().isAfter(LocalDate.now()), "La tarjeta debe estar vigente.");
            Validaciones.requerir(tarjeta.getTipoTarjeta() != null, "El tipo de tarjeta es obligatorio.");
            TarjetaBancaria copia = new TarjetaBancaria();
            copia.setNumeroTarjetaEnmascarado(validarNumero(tarjeta.getNumeroTarjetaEnmascarado()));
            copia.setFechaVencimiento(tarjeta.getFechaVencimiento());
            copia.setTipoTarjeta(tarjeta.getTipoTarjeta());
            metodo = copia;
        } else if (datos instanceof BilleteraDigital billetera) {
            BilleteraDigital copia = new BilleteraDigital();
            copia.setNumeroTelefonoEnmascarado(validarNumero(billetera.getNumeroTelefonoEnmascarado()));
            copia.setPlanActivo(billetera.isPlanActivo());
            metodo = copia;
        } else {
            throw new me.Business.excepcion.ValidacionException("El tipo de método de pago no está permitido.");
        }
        metodo.setTitular(Validaciones.texto(datos.getTitular(), "El titular", 150));
        metodo.setProveedor(Validaciones.texto(datos.getProveedor(), "El proveedor", 100));
        Validaciones.requerir(datos.getAlias() == null || datos.getAlias().length() <= 100,
                "El alias no puede superar los 100 caracteres.");
        metodo.setAlias(datos.getAlias() == null ? null : datos.getAlias().trim());
        return metodo;
    }

    private static String validarNumero(String numero) {
        String enmascarado = Validaciones.texto(numero, "El número enmascarado", 30);
        Validaciones.requerir(enmascarado.matches("[xX*•][xX*• -]*[0-9]{1,4}"),
                "Guarda el número enmascarado y como máximo sus cuatro últimos dígitos.");
        return enmascarado;
    }

    private Usuario referencia(int idUsuario) {
        Usuario usuario = new Usuario();
        usuario.setId(idUsuario);
        return usuario;
    }
}
