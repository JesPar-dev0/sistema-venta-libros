package me.Business.reporte;

import java.time.LocalDate;
import java.util.List;

public class ReporteProductos {
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final List<DetalleProducto> detalles;

    public ReporteProductos(LocalDate fechaInicio, LocalDate fechaFin, List<DetalleProducto> detalles) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.detalles = List.copyOf(detalles);
    }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public List<DetalleProducto> getDetalles() { return detalles; }
}
