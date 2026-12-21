package me.Model.venta;

import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Pedido {
    private int id;
    private Usuario usuario;
    private List<Item> items;
    private double total;
    private int cantidadTotalLibros;
    private LocalDateTime fechaCreacion;
    private String usuarioCreacion;
    private boolean activo;
    private DireccionEnvio direccionEnvio;
    private EstadoPedido estado;
    private String codigoSeguimiento;
    private LocalDateTime fechaEntregaEstimada;

    public Pedido() {
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
        this.estado = EstadoPedido.EN_ALMACEN;
        this.fechaEntregaEstimada = this.fechaCreacion.plusDays(3);
        this.codigoSeguimiento = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Pedido(int id, Usuario usuario, Carrito carrito, DireccionEnvio direccionEnvio) {
        this();
        this.id = id;
        this.usuario = usuario;
        this.items = carrito.getItems();
        this.direccionEnvio = direccionEnvio;
        this.total = carrito.getTotal();
        this.cantidadTotalLibros = carrito.getCantidad();
    }

    public int getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public List<Item> getItems() { return items; }
    public double getTotal() { return total; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public boolean isActivo() { return activo; }
    public DireccionEnvio getDireccionEnvio() { return direccionEnvio; }
    public EstadoPedido getEstado() { return estado; }
    public String getCodigoSeguimiento() { return codigoSeguimiento; }
    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public int getCantidadTotalLibros() { return cantidadTotalLibros; }

    public void setId(int id) { this.id = id; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setItems(List<Item> items) {
        this.items = items;
        calcularTotal();
        calcularCantidadLibros();
    }
    public void setTotal(double total) { this.total = total; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setDireccionEnvio(DireccionEnvio direccionEnvio) { this.direccionEnvio = direccionEnvio; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public void setCodigoSeguimiento(String codigoSeguimiento) { this.codigoSeguimiento = codigoSeguimiento; }
    public void setFechaEntregaEstimada(LocalDateTime fechaEntregaEstimada) {
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }
    public void setCantidadTotalLibros(int cantidadTotalLibros) { this.cantidadTotalLibros = cantidadTotalLibros; }

    private void calcularTotal() {
        this.total = 0.0;
        for (Item item : this.items) {
            this.total += item.getSubTotal();
        }
    }

    private void calcularCantidadLibros() {
        int suma = 0;
        for (Item item : this.items) {
            suma += item.getCantidad();
        }
        this.cantidadTotalLibros = suma;
    }
}
