package me.Business.catalogo;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.Business.excepcion.StockInsuficienteException;
import me.DAO.catalogo.CategoriaDAO;
import me.DAO.catalogo.CategoriaDAOImpl;
import me.DAO.catalogo.LibroDAO;
import me.DAO.catalogo.LibroDAOImpl;
import me.DAO.catalogo.ResenaDAO;
import me.DAO.catalogo.ResenaDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.catalogo.Categoria;
import me.Model.catalogo.Libro;
import me.Model.usuario.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LibroBusiness {
    private final LibroDAO libroDAO;
    private final CategoriaDAO categoriaDAO;
    private final ResenaDAO resenaDAO;
    private final UsuarioDAO usuarioDAO;

    public LibroBusiness() {
        this(new LibroDAOImpl(), new CategoriaDAOImpl(), new ResenaDAOImpl(), new UsuarioDAOImpl());
    }

    public LibroBusiness(LibroDAO libroDAO, CategoriaDAO categoriaDAO, ResenaDAO resenaDAO, UsuarioDAO usuarioDAO) {
        this.libroDAO = libroDAO;
        this.categoriaDAO = categoriaDAO;
        this.resenaDAO = resenaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public List<Libro> listarCatalogo(int limite, int pagina) {
        Validaciones.paginacion(limite, pagina);
        return OperacionBusiness.ejecutar("No se pudo consultar el catálogo.",
                () -> libroDAO.listarCatalogo(true, limite, pagina));
    }

    public List<Libro> listarCatalogo(int idAdministrador, boolean activos, int limite, int pagina) {
        Validaciones.paginacion(limite, pagina);
        return OperacionBusiness.ejecutar("No se pudo consultar el catálogo administrativo.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            return libroDAO.listarCatalogo(activos, limite, pagina);
        });
    }

    public List<Libro> buscarPorFiltro(String titulo, String autor, Integer idCategoria, Double precioMin,
                                     Double precioMax, int limite, int pagina) {
        Validaciones.paginacion(limite, pagina);
        if (idCategoria != null) Validaciones.id(idCategoria, "categoría");
        if (precioMin != null) Validaciones.importe(precioMin, "precio mínimo", true);
        if (precioMax != null) Validaciones.importe(precioMax, "precio máximo", true);
        Validaciones.requerir(precioMin == null || precioMax == null || precioMin <= precioMax,
                "El precio mínimo no puede superar al máximo.");
        return OperacionBusiness.ejecutar("No se pudo buscar los libros.",
                () -> libroDAO.buscarPorFiltro(titulo, autor, idCategoria, precioMin, precioMax, true, limite, pagina));
    }

    public Libro leer(int idLibro) {
        Validaciones.id(idLibro, "libro");
        return OperacionBusiness.ejecutar("No se pudo consultar el libro.", () -> {
            Libro libro = libroActivo(idLibro);
            libro.setCategoria(categoriaDAO.leer(libro.getCategoria().getId()));
            return libro;
        });
    }

    public DetalleLibro obtenerDetalle(int idLibro, int limiteResenas, int paginaResenas) {
        Validaciones.id(idLibro, "libro");
        Validaciones.paginacion(limiteResenas, paginaResenas);
        return OperacionBusiness.ejecutar("No se pudo consultar el detalle del libro.", () -> {
            Libro libro = libroActivo(idLibro);
            libro.setCategoria(categoriaDAO.leer(libro.getCategoria().getId()));
            return new DetalleLibro(libro, resenaDAO.listarPorLibro(idLibro, limiteResenas, paginaResenas));
        });
    }

    public List<Libro> listarMasVendidos(int cantidad, LocalDate fechaInicial) {
        Validaciones.paginacion(cantidad, 1);
        Validaciones.requerir(fechaInicial != null && !fechaInicial.isAfter(LocalDate.now()),
                "La fecha inicial es obligatoria y no puede estar en el futuro.");
        return OperacionBusiness.ejecutar("No se pudo consultar los libros más vendidos.",
                () -> libroDAO.listarMasVendidos(cantidad, fechaInicial));
    }

    public Libro insertar(int idAdministrador, Libro libro) {
        validarLibro(libro);
        return OperacionBusiness.ejecutar("No se pudo registrar el libro.", () -> {
            Usuario administrador = AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            libro.setCategoria(categoriaActiva(libro.getCategoria().getId()));
            libro.setId(0);
            libro.setActivo(true);
            libro.setUsuarioCreacion(administrador.getEmail());
            libro.setFechaCreacion(LocalDateTime.now());
            libroDAO.insertar(libro);
            return libro;
        });
    }

    public void modificar(int idAdministrador, Libro libro) {
        validarLibro(libro);
        Validaciones.id(libro.getId(), "libro");
        OperacionBusiness.ejecutar("No se pudo modificar el libro.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Libro registrado = libroDAO.leerParaActualizar(libro.getId());
            Validaciones.requerir(registrado != null, "El libro no existe.");
            libro.setCategoria(categoriaActiva(libro.getCategoria().getId()));
            libro.setActivo(registrado.isActivo());
            libro.setUsuarioCreacion(registrado.getUsuarioCreacion());
            libro.setFechaCreacion(registrado.getFechaCreacion());
            libroDAO.modificar(libro);
        });
    }

    public void eliminar(int idAdministrador, int idLibro) {
        Validaciones.id(idLibro, "libro");
        OperacionBusiness.ejecutar("No se pudo eliminar el libro.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Validaciones.requerir(libroDAO.leer(idLibro) != null, "El libro no existe.");
            libroDAO.eliminar(idLibro);
        });
    }

    public void reactivar(int idAdministrador, int idLibro) {
        Validaciones.id(idLibro, "libro");
        OperacionBusiness.ejecutar("No se pudo reactivar el libro.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Libro libro = libroDAO.leer(idLibro);
            Validaciones.requerir(libro != null, "El libro no existe.");
            categoriaActiva(libro.getCategoria().getId());
            libroDAO.reactivar(idLibro);
        });
    }

    public void cambiarPrecio(int idAdministrador, int idLibro, double nuevoPrecio) {
        Validaciones.id(idLibro, "libro");
        Validaciones.importe(nuevoPrecio, "precio", false);
        OperacionBusiness.ejecutar("No se pudo cambiar el precio del libro.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            libroActivo(idLibro);
            libroDAO.cambiarPrecio(idLibro, nuevoPrecio);
        });
    }

    public void actualizarStock(int idAdministrador, int idLibro, int cantidad) {
        Validaciones.id(idLibro, "libro");
        Validaciones.requerir(cantidad != 0 && cantidad != Integer.MIN_VALUE,
                "La variación de stock debe ser distinta de cero.");
        OperacionBusiness.ejecutar("No se pudo actualizar el stock del libro.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Libro libro = libroDAO.leerParaActualizar(idLibro);
            Validaciones.requerir(libro != null && libro.isActivo(), "El libro no está disponible.");
            Validaciones.requerir((long) libro.getStockFisico() + cantidad <= Integer.MAX_VALUE,
                    "El stock supera el máximo permitido.");
            if (cantidad > 0) libroDAO.actualizarStock(idLibro, cantidad);
            else if (!libroDAO.descontarStock(idLibro, -cantidad))
                throw new StockInsuficienteException("El stock no puede quedar negativo.");
        });
    }

    private Libro libroActivo(int idLibro) {
        Libro libro = libroDAO.leer(idLibro);
        Validaciones.requerir(libro != null && libro.isActivo(), "El libro no está disponible.");
        return libro;
    }

    private Categoria categoriaActiva(int idCategoria) {
        Categoria categoria = categoriaDAO.leer(idCategoria);
        Validaciones.requerir(categoria != null && categoria.isActivo(), "La categoría no está disponible.");
        return categoria;
    }

    private void validarLibro(Libro libro) {
        Validaciones.requerir(libro != null, "El libro es obligatorio.");
        libro.setTitulo(Validaciones.texto(libro.getTitulo(), "título", 255));
        libro.setAutor(Validaciones.texto(libro.getAutor(), "autor", 200));
        libro.setIsbn(Validaciones.texto(libro.getIsbn(), "ISBN", 20));
        libro.setEditorial(Validaciones.texto(libro.getEditorial(), "editorial", 150));
        libro.setSinopsis(Validaciones.texto(libro.getSinopsis(), "sinopsis", 16000));
        Validaciones.importe(libro.getPrecioBase(), "precio", false);
        Validaciones.requerir(libro.getStockFisico() >= 0, "El stock no puede ser negativo.");
        Validaciones.requerir(libro.getCategoria() != null, "La categoría es obligatoria.");
        Validaciones.id(libro.getCategoria().getId(), "categoría");
        Validaciones.requerir(libro.getAnioEdicion() >= 0 && libro.getAnioEdicion() <= LocalDate.now().getYear() + 1,
                "El año de edición no es válido.");
        Validaciones.requerir(libro.getNumeroPaginas() >= 0, "El número de páginas no puede ser negativo.");
        if (libro.getPeso() != null) Validaciones.importe(libro.getPeso(), "peso", true);
        if (libro.getAlto() != null) Validaciones.importe(libro.getAlto(), "alto", true);
        if (libro.getAncho() != null) Validaciones.importe(libro.getAncho(), "ancho", true);
        Validaciones.requerir(libro.getNumeroTomo() == null || libro.getNumeroTomo() > 0,
                "El número de tomo debe ser positivo.");
        Validaciones.requerir(libro.getProveedor() == null || libro.getProveedor().length() <= 150,
                "El proveedor admite hasta 150 caracteres.");
        Validaciones.requerir(libro.getSaga() == null || libro.getSaga().length() <= 150,
                "La saga admite hasta 150 caracteres.");
    }
}
