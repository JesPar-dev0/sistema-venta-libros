package me.Business.catalogo;

import me.Business.AccesoBusiness;
import me.Business.OperacionBusiness;
import me.Business.Validaciones;
import me.DAO.catalogo.CategoriaDAO;
import me.DAO.catalogo.CategoriaDAOImpl;
import me.DAO.usuario.UsuarioDAO;
import me.DAO.usuario.UsuarioDAOImpl;
import me.Model.catalogo.Categoria;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class CategoriaBusiness {
    private final CategoriaDAO categoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public CategoriaBusiness() {
        this(new CategoriaDAOImpl(), new UsuarioDAOImpl());
    }

    public CategoriaBusiness(CategoriaDAO categoriaDAO, UsuarioDAO usuarioDAO) {
        this.categoriaDAO = categoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    public List<Categoria> listarTodas() {
        return OperacionBusiness.ejecutar("No se pudo consultar las categorías.", () -> categoriaDAO.listarTodas(true));
    }

    public List<Categoria> listarTodas(int idAdministrador, boolean activos) {
        return OperacionBusiness.ejecutar("No se pudo consultar las categorías.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            return categoriaDAO.listarTodas(activos);
        });
    }

    public Categoria leer(int idCategoria) {
        Validaciones.id(idCategoria, "categoría");
        return OperacionBusiness.ejecutar("No se pudo consultar la categoría.", () -> {
            Categoria categoria = categoriaDAO.leer(idCategoria);
            Validaciones.requerir(categoria != null && categoria.isActivo(), "La categoría no está disponible.");
            return categoria;
        });
    }

    public Categoria insertar(int idAdministrador, Categoria categoria) {
        validarCategoria(categoria);
        return OperacionBusiness.ejecutar("No se pudo registrar la categoría.", () -> {
            Usuario administrador = AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            categoria.setId(0);
            categoria.setActivo(true);
            categoria.setUsuarioCreacion(administrador.getEmail());
            categoria.setFechaCreacion(LocalDateTime.now());
            categoriaDAO.insertar(categoria);
            return categoria;
        });
    }

    public void modificar(int idAdministrador, Categoria categoria) {
        validarCategoria(categoria);
        Validaciones.id(categoria.getId(), "categoría");
        OperacionBusiness.ejecutar("No se pudo modificar la categoría.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Categoria registrada = categoriaDAO.leer(categoria.getId());
            Validaciones.requerir(registrada != null, "La categoría no existe.");
            categoria.setActivo(registrada.isActivo());
            categoria.setUsuarioCreacion(registrada.getUsuarioCreacion());
            categoria.setFechaCreacion(registrada.getFechaCreacion());
            categoriaDAO.modificar(categoria);
        });
    }

    public void eliminar(int idAdministrador, int idCategoria) {
        Validaciones.id(idCategoria, "categoría");
        OperacionBusiness.ejecutar("No se pudo eliminar la categoría.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Validaciones.requerir(categoriaDAO.leer(idCategoria) != null, "La categoría no existe.");
            categoriaDAO.eliminar(idCategoria);
        });
    }

    public void reactivar(int idAdministrador, int idCategoria) {
        Validaciones.id(idCategoria, "categoría");
        OperacionBusiness.ejecutar("No se pudo reactivar la categoría.", () -> {
            AccesoBusiness.administrador(usuarioDAO, idAdministrador);
            Validaciones.requerir(categoriaDAO.leer(idCategoria) != null, "La categoría no existe.");
            categoriaDAO.reactivar(idCategoria);
        });
    }

    private void validarCategoria(Categoria categoria) {
        Validaciones.requerir(categoria != null, "La categoría es obligatoria.");
        categoria.setNombre(Validaciones.texto(categoria.getNombre(), "nombre de categoría", 100));
        Validaciones.requerir(categoria.getDescripcion() == null || categoria.getDescripcion().length() <= 16000,
                "La descripción admite hasta 16000 caracteres.");
    }
}
