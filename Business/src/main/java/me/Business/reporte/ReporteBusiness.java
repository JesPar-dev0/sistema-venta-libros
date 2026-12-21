package me.Business.reporte;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.catalogo.CategoriaDAO;
import me.DAO.catalogo.CategoriaDAOImpl;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.DAO.venta.PedidoDAO;
import me.DAO.venta.PedidoDAOImpl;
import me.Model.catalogo.Libro;
import me.Model.catalogo.Categoria;
import me.Model.usuario.Usuario;
import me.Model.venta.Item;
import me.Model.venta.Pedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteBusiness {
    private final UsuarioDAO usuarioDAO;
    private final PedidoDAO pedidoDAO;
    private final LibroDAO libroDAO;
    private final CategoriaDAO categoriaDAO;

    public ReporteBusiness() {
        this(new UsuarioDAOImpl(), new PedidoDAOImpl(), new LibroDAOImpl(), new CategoriaDAOImpl());
    }

    public ReporteBusiness(UsuarioDAO usuarioDAO, PedidoDAO pedidoDAO, LibroDAO libroDAO,
                           CategoriaDAO categoriaDAO) {
        this.usuarioDAO = usuarioDAO;
        this.pedidoDAO = pedidoDAO;
        this.libroDAO = libroDAO;
        this.categoriaDAO = categoriaDAO;
    }

    public ReporteProductos generarProductos(int idAdministrador, LocalDate fechaInicio, LocalDate fechaFin) {
        return OperacionBusiness.ejecutar("No se pudo generar el reporte de productos.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            validarPeriodo(fechaInicio, fechaFin);
            Map<Integer, ResumenProducto> resumenes = new HashMap<>();
            Map<Integer, Libro> libros = new HashMap<>();
            Map<Integer, Categoria> categorias = new HashMap<>();
            for (Pedido pedido : pedidoDAO.listarPorPeriodo(fechaInicio, fechaFin)) {
                for (Item item : pedido.getItems()) {
                    int idLibro = item.getLibro().getId();
                    ResumenProducto resumen = resumenes.computeIfAbsent(idLibro, id -> new ResumenProducto());
                    resumen.cantidad += item.getCantidad();
                    resumen.monto = resumen.monto.add(BigDecimal.valueOf(item.getSubTotal()));
                }
            }
            List<DetalleProducto> detalles = new ArrayList<>();
            for (Map.Entry<Integer, ResumenProducto> entry : resumenes.entrySet()) {
                int idLibro = entry.getKey();
                Libro libro = obtenerLibro(libros, idLibro);
                String titulo = libro != null ? libro.getTitulo() : "Libro #" + idLibro;
                String categoria = categoria(categorias, libro);
                ResumenProducto resumen = entry.getValue();
                detalles.add(new DetalleProducto(idLibro, titulo, categoria, resumen.cantidad, resumen.monto));
            }
            detalles.sort(Comparator.comparing(DetalleProducto::getMontoTotal).reversed()
                    .thenComparingInt(DetalleProducto::getIdLibro));
            return new ReporteProductos(fechaInicio, fechaFin, detalles);
        });
    }

    public ReporteUsuarios generarUsuarios(int idAdministrador, YearMonth mes) {
        return OperacionBusiness.ejecutar("No se pudo generar el reporte de usuarios.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Validaciones.requerir(mes != null, "El mes es obligatorio.");
            Map<Integer, ResumenUsuario> resumenes = new HashMap<>();
            int pagina = 1;
            List<Usuario> lote;
            do {
                lote = usuarioDAO.listarTodos(100, pagina++);
                for (Usuario usuario : lote) resumenes.put(usuario.getId(), new ResumenUsuario(usuario));
            } while (lote.size() == 100);

            Map<Integer, Libro> libros = new HashMap<>();
            Map<Integer, Categoria> categorias = new HashMap<>();
            for (Pedido pedido : pedidoDAO.listarPorPeriodo(mes.atDay(1), mes.atEndOfMonth())) {
                ResumenUsuario resumen = resumenes.get(pedido.getUsuario().getId());
                if (resumen == null) continue;
                resumen.total = resumen.total.add(BigDecimal.valueOf(pedido.getTotal()));
                for (Item item : pedido.getItems()) {
                    Libro libro = obtenerLibro(libros, item.getLibro().getId());
                    String categoria = categoria(categorias, libro);
                    if (categoria != null) resumen.cantidades.merge(categoria, item.getCantidad(), Integer::sum);
                }
            }

            List<DetalleUsuario> detalles = new ArrayList<>();
            for (ResumenUsuario resumen : resumenes.values()) {
                Usuario usuario = resumen.usuario;
                String categoriaMasComprada = resumen.cantidades.entrySet().stream()
                        .sorted(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
                                .reversed().thenComparing(Map.Entry::getKey))
                        .map(Map.Entry::getKey).findFirst().orElse(null);
                detalles.add(new DetalleUsuario(usuario.getId(), usuario.getNombre() + " " + usuario.getApellidos(),
                        usuario.getEmail(), usuario.isActivo(), resumen.total, usuario.getTiempoTotal(),
                        categoriaMasComprada));
            }
            detalles.sort(Comparator.comparing(DetalleUsuario::getTotalGastado).reversed()
                    .thenComparingInt(DetalleUsuario::getIdUsuario));
            return new ReporteUsuarios(mes, detalles);
        });
    }

    private void validarPeriodo(LocalDate fechaInicio, LocalDate fechaFin) {
        Validaciones.requerir(fechaInicio != null && fechaFin != null && !fechaInicio.isAfter(fechaFin)
                && !fechaFin.equals(LocalDate.MAX), "El período debe ser válido.");
    }

    private Libro obtenerLibro(Map<Integer, Libro> cache, int idLibro) {
        if (!cache.containsKey(idLibro)) cache.put(idLibro, libroDAO.leer(idLibro));
        return cache.get(idLibro);
    }

    private String categoria(Map<Integer, Categoria> cache, Libro libro) {
        if (libro == null || libro.getCategoria() == null) return null;
        int idCategoria = libro.getCategoria().getId();
        if (!cache.containsKey(idCategoria)) cache.put(idCategoria, categoriaDAO.leer(idCategoria));
        Categoria categoria = cache.get(idCategoria);
        return categoria != null ? categoria.getNombre() : null;
    }

    private static class ResumenProducto {
        private int cantidad;
        private BigDecimal monto = BigDecimal.ZERO;
    }

    private static class ResumenUsuario {
        private final Usuario usuario;
        private BigDecimal total = BigDecimal.ZERO;
        private final Map<String, Integer> cantidades = new HashMap<>();

        private ResumenUsuario(Usuario usuario) { this.usuario = usuario; }
    }
}
