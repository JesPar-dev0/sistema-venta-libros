package me.Business.venta;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.Business.excepcion.StockInsuficienteException;
import me.Business.usuario.MetodoPagoBusiness;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.usuario.DireccionEnvioDAO;
import me.DAO.usuario.DireccionEnvioDAOImpl;
import me.DAO.usuario.MetodoPagoDAO;
import me.DAO.usuario.MetodoPagoDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.DAO.venta.PagoDAO;
import me.DAO.venta.PagoDAOImpl;
import me.DAO.venta.PedidoDAO;
import me.DAO.venta.PedidoDAOImpl;
import me.Model.catalogo.Libro;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.MetodoPago;
import me.Model.usuario.Usuario;
import me.Model.venta.Carrito;
import me.Model.venta.Item;
import me.Model.venta.Pago;
import me.Model.venta.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class CompraBusiness {
    private final UsuarioDAO usuarioDAO;
    private final DireccionEnvioDAO direccionEnvioDAO;
    private final MetodoPagoDAO metodoPagoDAO;
    private final LibroDAO libroDAO;
    private final PedidoDAO pedidoDAO;
    private final PagoDAO pagoDAO;
    private final PagoSimulado pagoSimulado;

    public CompraBusiness() {
        this(new UsuarioDAOImpl(), new DireccionEnvioDAOImpl(), new MetodoPagoDAOImpl(),
                new LibroDAOImpl(), new PedidoDAOImpl(), new PagoDAOImpl(), new PagoSimulado());
    }

    public CompraBusiness(UsuarioDAO usuarioDAO, DireccionEnvioDAO direccionEnvioDAO,
                          MetodoPagoDAO metodoPagoDAO, LibroDAO libroDAO, PedidoDAO pedidoDAO,
                          PagoDAO pagoDAO, PagoSimulado pagoSimulado) {
        this.usuarioDAO = usuarioDAO;
        this.direccionEnvioDAO = direccionEnvioDAO;
        this.metodoPagoDAO = metodoPagoDAO;
        this.libroDAO = libroDAO;
        this.pedidoDAO = pedidoDAO;
        this.pagoDAO = pagoDAO;
        this.pagoSimulado = pagoSimulado;
    }

    public Pedido comprar(int idUsuario, Carrito carrito, int idDireccion, int idMetodoPago) {
        return comprar(idUsuario, carrito, idDireccion, idMetodoPago, null);
    }

    public Pedido comprarConMetodoNuevo(int idUsuario, Carrito carrito, int idDireccion, MetodoPago nuevoMetodo) {
        return comprar(idUsuario, carrito, idDireccion, 0, nuevoMetodo);
    }

    private Pedido comprar(int idUsuario, Carrito carrito, int idDireccion, int idMetodoPago,
                           MetodoPago nuevoMetodo) {
        Validaciones.requerir(carrito != null, "El carrito es obligatorio.");
        synchronized (carrito) {
            Pedido pedido = OperacionBusiness.ejecutar("No se pudo registrar la compra.", () -> {
                Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
                Validaciones.requerir(carrito.getUsuario() != null, "El carrito no tiene propietario.");
                AccesoBusiness.propietario(carrito.getUsuario().getId(), idUsuario);
                DireccionEnvio direccion = direccionPropia(idUsuario, idDireccion);
                MetodoPago metodo = nuevoMetodo == null ? metodoPropio(idUsuario, idMetodoPago) :
                        MetodoPagoBusiness.prepararNuevo(nuevoMetodo);
                Validaciones.requerir(metodo.validarEstado(), "El método de pago no está vigente.");
                List<Item> items = prepararItems(carrito.getItems(), usuario.getEmail());
                Validaciones.requerir(!items.isEmpty(), "El carrito está vacío.");
                Carrito actualizado = new Carrito(usuario, items);
                Validaciones.importe(actualizado.getTotal(), "El total", false);
                pagoSimulado.procesar();
                if (nuevoMetodo != null) {
                    metodo.setUsuario(usuario);
                    metodo.setUsuarioCreacion(usuario.getEmail());
                    metodo.setFechaCreacion(LocalDateTime.now());
                    metodoPagoDAO.insertar(metodo);
                }
                Pedido nuevoPedido = new Pedido(0, usuario, actualizado, direccion);
                nuevoPedido.setUsuarioCreacion(usuario.getEmail());
                nuevoPedido.setCodigoSeguimiento("TRK-" + UUID.randomUUID());
                pedidoDAO.insertar(nuevoPedido);
                for (Item item : items) {
                    if (!libroDAO.descontarStock(item.getLibro().getId(), item.getCantidad())) {
                        throw new StockInsuficienteException("El stock cambió durante la compra.");
                    }
                }
                Pago pago = new Pago(0, nuevoPedido, metodo);
                pago.setTransaccionId("TXN-" + UUID.randomUUID());
                pago.setUsuarioCreacion(usuario.getEmail());
                pago.setFechaCreacion(LocalDateTime.now());
                pagoDAO.insertar(pago);
                return nuevoPedido;
            });
            carrito.vaciar();
            return pedido;
        }
    }

    private DireccionEnvio direccionPropia(int idUsuario, int idDireccion) {
        Validaciones.id(idDireccion, "La dirección");
        DireccionEnvio direccion = direccionEnvioDAO.leer(idDireccion);
        Validaciones.requerir(direccion != null && direccion.isActivo() && direccion.getUsuario() != null,
                "La dirección no está disponible.");
        AccesoBusiness.propietario(direccion.getUsuario().getId(), idUsuario);
        return direccion;
    }

    private MetodoPago metodoPropio(int idUsuario, int idMetodoPago) {
        Validaciones.id(idMetodoPago, "El método de pago");
        MetodoPago metodo = metodoPagoDAO.leer(idMetodoPago);
        Validaciones.requerir(metodo != null && metodo.isActivo() && metodo.getUsuario() != null,
                "El método de pago no está disponible.");
        AccesoBusiness.propietario(metodo.getUsuario().getId(), idUsuario);
        return metodo;
    }

    private List<Item> prepararItems(List<Item> originales, String actor) {
        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (Item item : originales) {
            Validaciones.requerir(item != null && item.getLibro() != null && item.getLibro().getId() > 0 &&
                    item.getCantidad() > 0, "El carrito contiene un artículo inválido.");
            cantidades.merge(item.getLibro().getId(), item.getCantidad(), Math::addExact);
        }
        List<Item> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            Libro libro = libroDAO.leerParaActualizar(entrada.getKey());
            Validaciones.requerir(libro != null && libro.isActivo(), "Uno de los libros ya no está disponible.");
            if (!libro.tieneStockSuficiente(entrada.getValue())) {
                throw new StockInsuficienteException("No hay stock suficiente de " + libro.getTitulo() + ".");
            }
            Validaciones.importe(libro.getPrecioBase(), "El precio", false);
            Item item = new Item(0, libro, entrada.getValue());
            item.setSubTotal(BigDecimal.valueOf(libro.getPrecioBase()).multiply(
                    BigDecimal.valueOf(entrada.getValue())).doubleValue());
            item.setUsuarioCreacion(actor);
            item.setFechaCreacion(LocalDateTime.now());
            items.add(item);
        }
        return items;
    }
}
