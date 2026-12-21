package me.Business.venta;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.Business.excepcion.StockInsuficienteException;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.usuario.DireccionEnvioDAO;
import me.DAO.usuario.DireccionEnvioDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.catalogo.Libro;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Usuario;
import me.Model.venta.Carrito;
import me.Model.venta.Item;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CarritoBusiness {
    private final LibroDAO libroDAO;
    private final UsuarioDAO usuarioDAO;
    private final DireccionEnvioDAO direccionEnvioDAO;

    public CarritoBusiness() {
        this(new LibroDAOImpl(), new UsuarioDAOImpl(), new DireccionEnvioDAOImpl());
    }

    public CarritoBusiness(LibroDAO libroDAO, UsuarioDAO usuarioDAO, DireccionEnvioDAO direccionEnvioDAO) {
        this.libroDAO = libroDAO;
        this.usuarioDAO = usuarioDAO;
        this.direccionEnvioDAO = direccionEnvioDAO;
    }

    public Carrito crear(int idUsuario) {
        return OperacionBusiness.ejecutar("No se pudo crear el carrito.", () -> {
            Usuario usuario = AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            Carrito carrito = new Carrito();
            carrito.setUsuario(usuario);
            carrito.setUsuarioCreacion(usuario.getEmail());
            carrito.setFechaCreacion(LocalDateTime.now());
            return carrito;
        });
    }

    public Carrito agregar(int idUsuario, Carrito carrito, int idLibro, int cantidad) {
        Validaciones.id(idLibro, "El libro");
        Validaciones.requerir(cantidad > 0, "La cantidad debe ser positiva.");
        return cambiar(idUsuario, carrito, idLibro, cantidad, true, false);
    }

    public Carrito modificarCantidad(int idUsuario, Carrito carrito, int idLibro, int cantidad) {
        Validaciones.id(idLibro, "El libro");
        Validaciones.requerir(cantidad >= 0, "La cantidad no puede ser negativa.");
        return cambiar(idUsuario, carrito, idLibro, cantidad, false, true);
    }

    public Carrito eliminar(int idUsuario, Carrito carrito, int idLibro) {
        Validaciones.id(idLibro, "El libro");
        return cambiar(idUsuario, carrito, idLibro, 0, false, false);
    }

    public Carrito vaciar(int idUsuario, Carrito carrito) {
        synchronized (carrito) {
            OperacionBusiness.ejecutar("No se pudo vaciar el carrito.", () -> {
                AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
                comprobarPropietario(idUsuario, carrito);
            });
            carrito.vaciar();
            return carrito;
        }
    }

    public ResumenCompra resumen(int idUsuario, Carrito carrito, int idDireccion) {
        return OperacionBusiness.ejecutar("No se pudo consultar el resumen de compra.", () -> {
            AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
            comprobarPropietario(idUsuario, carrito);
            Validaciones.id(idDireccion, "La dirección");
            DireccionEnvio direccion = direccionEnvioDAO.leer(idDireccion);
            Validaciones.requerir(direccion != null && direccion.isActivo() && direccion.getUsuario() != null,
                    "La dirección no está disponible.");
            AccesoBusiness.propietario(direccion.getUsuario().getId(), idUsuario);
            List<Item> items = reconstruir(carrito.getItems());
            Validaciones.requerir(!items.isEmpty(), "El carrito está vacío.");
            Carrito actual = new Carrito(carrito.getUsuario(), items);
            return new ResumenCompra(items, direccion, actual.getTotal(), actual.getCantidad());
        });
    }

    private Carrito cambiar(int idUsuario, Carrito carrito, int idLibro, int cantidad,
                            boolean acumular, boolean debeExistir) {
        Validaciones.requerir(carrito != null, "El carrito es obligatorio.");
        synchronized (carrito) {
            List<Item> items = OperacionBusiness.ejecutar("No se pudo modificar el carrito.", () -> {
                AccesoBusiness.usuarioActivo(usuarioDAO, idUsuario);
                comprobarPropietario(idUsuario, carrito);
                Map<Integer, Integer> cantidades = cantidades(carrito.getItems());
                Validaciones.requerir(!debeExistir || cantidades.containsKey(idLibro),
                        "El libro no está en el carrito.");
                if (cantidad == 0) cantidades.remove(idLibro);
                else if (acumular) cantidades.merge(idLibro, cantidad, Math::addExact);
                else cantidades.put(idLibro, cantidad);
                return reconstruir(cantidades);
            });
            carrito.setItems(items);
            return carrito;
        }
    }

    private void comprobarPropietario(int idUsuario, Carrito carrito) {
        Validaciones.requerir(carrito != null && carrito.getUsuario() != null,
                "El carrito no tiene un propietario.");
        AccesoBusiness.propietario(carrito.getUsuario().getId(), idUsuario);
    }

    private Map<Integer, Integer> cantidades(List<Item> items) {
        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (Item item : items) {
            Validaciones.requerir(item != null && item.getLibro() != null && item.getLibro().getId() > 0 &&
                    item.getCantidad() > 0, "El carrito contiene un artículo inválido.");
            cantidades.merge(item.getLibro().getId(), item.getCantidad(), Math::addExact);
        }
        return cantidades;
    }

    private List<Item> reconstruir(List<Item> items) {
        return reconstruir(cantidades(items));
    }

    private List<Item> reconstruir(Map<Integer, Integer> cantidades) {
        List<Item> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            Libro libro = libroDAO.leer(entrada.getKey());
            Validaciones.requerir(libro != null && libro.isActivo(), "Uno de los libros ya no está disponible.");
            if (!libro.tieneStockSuficiente(entrada.getValue())) {
                throw new StockInsuficienteException("No hay stock suficiente de " + libro.getTitulo() + ".");
            }
            Validaciones.importe(libro.getPrecioBase(), "El precio", false);
            Item item = new Item(0, libro, entrada.getValue());
            item.setSubTotal(BigDecimal.valueOf(libro.getPrecioBase()).multiply(
                    BigDecimal.valueOf(entrada.getValue())).doubleValue());
            items.add(item);
        }
        return items;
    }
}
