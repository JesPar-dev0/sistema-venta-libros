package me.Model.catalogo;

import me.Model.usuario.Usuario;

import java.time.LocalDateTime;

public class Libro {
    private int id;
    private String titulo;
    private String autor;
    private double precioBase;
    private boolean activo;
    private Categoria categoria;
    private String sinopsis;
    private String editorial;
    private String proveedor;
    private String isbn;
    private int anioEdicion;
    private int numeroPaginas;
    private Double peso;
    private Double alto;
    private Double ancho;
    private String saga;
    private Integer numeroTomo;
    private int stockFisico;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Libro() {
        this.activo = true;
    }

    public Libro(int id, String titulo, String autor, double precioBase, int stockFisico, Categoria categoria,
                 String sinopsis, String editorial, String proveedor, String isbn, int anioEdicion, int numeroPaginas,
                 Double peso, Double alto, Double ancho, String saga, Integer numeroTomo) {
        this();
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.precioBase = precioBase;
        this.stockFisico = stockFisico;
        this.categoria = categoria;
        this.sinopsis = sinopsis;
        this.editorial = editorial;
        this.proveedor = proveedor;
        this.isbn = isbn;
        this.anioEdicion = anioEdicion;
        this.numeroPaginas = numeroPaginas;
        this.peso = peso;
        this.alto = alto;
        this.ancho = ancho;
        this.saga = saga;
        this.numeroTomo = numeroTomo;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public double getPrecioBase() { return precioBase; }
    public boolean isActivo() { return activo; }
    public Categoria getCategoria() { return categoria; }
    public String getSinopsis() {
        return sinopsis;
    }
    public String getEditorial() {
        return editorial;
    }
    public String getProveedor() {
        return proveedor;
    }
    public String getIsbn() {
        return isbn;
    }
    public int getAnioEdicion() { return anioEdicion; }
    public int getNumeroPaginas() {
        return numeroPaginas;
    }
    public Double getPeso() { return peso; }
    public Double getAlto() { return alto; }
    public Double getAncho() { return ancho; }
    public String getSaga() { return saga; }
    public Integer getNumeroTomo() { return numeroTomo; }
    public int getStockFisico() { return stockFisico; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setAutor(String autor) { this.autor = autor; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }
    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }
    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    public void setAnioEdicion(int anioEdicion) {
        this.anioEdicion = anioEdicion;
    }
    public void setNumeroPaginas(int numeroPaginas) { this.numeroPaginas = numeroPaginas; }
    public void setPeso(Double peso) {
        this.peso = peso;
    }
    public void setAlto(Double alto) {
        this.alto = alto;
    }
    public void setAncho(Double ancho) {
        this.ancho = ancho;
    }
    public void setSaga(String saga) { this.saga = saga; }
    public void setNumeroTomo(Integer numeroTomo) { this.numeroTomo = numeroTomo; }
    public void setStockFisico(int stockFisico) { this.stockFisico = stockFisico; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public boolean tieneStockSuficiente(int cantidad) {
        return this.activo && cantidad > 0 && this.stockFisico >= cantidad;
    }
}
