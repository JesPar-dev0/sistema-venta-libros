package me.Model.usuario;

import me.Model.venta.TipoTarjeta;

import java.time.LocalDate;

public class TarjetaBancaria extends MetodoPago {
    private String numeroTarjetaEnmascarado;
    private LocalDate fechaVencimiento;
    private TipoTarjeta tipoTarjeta;

    public TarjetaBancaria() { super(); }

    public TarjetaBancaria(int id, String titular, String proveedor, Usuario usuario, String alias,
                           String numeroTarjetaEnmascarado, LocalDate fechaVencimiento, TipoTarjeta tipoTarjeta) {
        super(id, titular, proveedor, usuario, alias);
        this.numeroTarjetaEnmascarado = numeroTarjetaEnmascarado;
        this.fechaVencimiento = fechaVencimiento;
        this.tipoTarjeta = tipoTarjeta;
    }

    public String getNumeroTarjetaEnmascarado() { return numeroTarjetaEnmascarado; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public TipoTarjeta getTipoTarjeta() { return tipoTarjeta; }

    public void setNumeroTarjetaEnmascarado(String numeroTarjetaEnmascarado) { this.numeroTarjetaEnmascarado = numeroTarjetaEnmascarado; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public void setTipoTarjeta(TipoTarjeta tipoTarjeta) { this.tipoTarjeta = tipoTarjeta; }

    @Override
    public boolean validarEstado() {
        return fechaVencimiento.isAfter(LocalDate.now()) && activo;
    }
}
