package me.Model.venta;

import me.Model.usuario.MetodoPago;
import me.Model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.UUID;

public class Pago {
    private int id;
    private Pedido pedido;
    private MetodoPago metodoPago;
    private double monto;
    private String transaccionId;
    private LocalDateTime fechaPago;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Pago() {
        this.fechaPago = LocalDateTime.now();
        this.transaccionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Pago(int id, Pedido pedido, MetodoPago metodoPago) {
        this();
        this.id = id;
        this.pedido = pedido;
        this.metodoPago = metodoPago;
        this.monto = pedido.getTotal();
    }

    public int getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public double getMonto() { return monto; }
    public String getTransaccionId() { return transaccionId; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
        this.monto = pedido.getTotal();
    }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public void setMonto(double monto) { this.monto = monto; }
    public void setTransaccionId(String transaccionId) { this.transaccionId = transaccionId; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
