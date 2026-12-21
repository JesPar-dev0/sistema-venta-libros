package me.Model.venta;

import me.Model.catalogo.Libro;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Carrito {
    private Usuario usuario;
    private List<Item> items;
    private double total;
    private int cantidad;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Carrito() {
        this.items = new ArrayList<>();
        this.total = 0.0;
        this.cantidad = 0;
    }

    public Carrito(Usuario usuario, List<Item> items) {
        this.usuario = usuario;
        this.items = items;
        this.total = calcularTotal();
        this.cantidad = getCantidadTotalItems();
    }

    public Usuario getUsuario() { return usuario; }
    public List<Item> getItems() { return new ArrayList<>(items); }
    public double getTotal() { return total; }
    public int getCantidad() { return cantidad; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setItems(List<Item> items) {
        this.items = items;
        this.total = calcularTotal();
        this.cantidad = getCantidadTotalItems();
    }
    public void setTotal(double total) { this.total = total; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public void agregarItem(Libro libro, int cantidad) {
        if (cantidad <= 0) return;
        this.total += libro.getPrecioBase() * cantidad;
        this.cantidad += cantidad;
        for (Item item : this.items) {
            if (item.getLibro().getId() == libro.getId()) {
                item.setCantidad(item.getCantidad() + cantidad);
                return;
            }
        }
        Item nuevoItem = new Item(0, libro, cantidad);
        this.items.add(nuevoItem);
    }

    public void modificarCantidad(int idLibro, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(idLibro);
            return;
        }
        for (Item item : this.items) {
            if (item.getLibro().getId() == idLibro) {
                item.setCantidad(nuevaCantidad);
                calcularTotal();
                this.cantidad = getCantidadTotalItems();
                return;
            }
        }
    }

    public void eliminarItem(int idLibro) {
        this.items.removeIf(item -> item.getLibro().getId() == idLibro);
        calcularTotal();
        this.cantidad = getCantidadTotalItems();
    }

    public void vaciar() {
        this.items.clear();
        this.total = 0.0;
        this.cantidad = 0;
    }

    private int getCantidadTotalItems() {
        int suma = 0;
        for (Item item : this.items) {
            suma += item.getCantidad();
        }
        return suma;
    }

    private double calcularTotal() {
        this.total = 0.0;
        for (Item item : this.items) {
            this.total += item.getSubTotal();
        }
        return this.total;
    }
}
