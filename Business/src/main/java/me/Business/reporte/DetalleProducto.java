package me.Business.reporte;

import java.math.BigDecimal;

public class DetalleProducto {
    private final int idLibro;
    private final String titulo;
    private final String categoria;
    private final int cantidadVendida;
    private final BigDecimal montoTotal;

    public DetalleProducto(int idLibro, String titulo, String categoria, int cantidadVendida, BigDecimal montoTotal) {
        this.idLibro = idLibro;
        this.titulo = titulo;
        this.categoria = categoria;
        this.cantidadVendida = cantidadVendida;
        this.montoTotal = montoTotal;
    }

    public int getIdLibro() { return idLibro; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public int getCantidadVendida() { return cantidadVendida; }
    public BigDecimal getMontoTotal() { return montoTotal; }
}
