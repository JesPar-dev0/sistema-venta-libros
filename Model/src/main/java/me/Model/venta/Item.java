package me.Model.venta;

import me.Model.catalogo.Libro;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;

public class Item {
    private int id;
    private Libro libro;
    private int cantidad;
    private double precioUnitario;
    private double subTotal;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Item() {
    }

    public Item(int id, Libro libro, int cantidad) {
        this.id = id;
        this.libro = libro;
        this.cantidad = cantidad;
        this.precioUnitario = libro.getPrecioBase();
        this.subTotal = this.precioUnitario * this.cantidad;
    }

    public int getId() {
        return id;
    }
    public Libro getLibro() {
        return libro;
    }
    public int getCantidad() {
        return cantidad;
    }
    public double getPrecioUnitario() {
        return precioUnitario;
    }
    public double getSubTotal() {
        return subTotal;
    }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) {
        this.id = id;
    }
    public void setLibro(Libro libro) {
        this.libro = libro;
    }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        recalcularSubTotal();
    }
    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
        recalcularSubTotal();
    }
    public void setSubTotal(double subTotal) { this.subTotal = subTotal; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    private void recalcularSubTotal() {
        this.subTotal = this.precioUnitario * this.cantidad;
    }
}
