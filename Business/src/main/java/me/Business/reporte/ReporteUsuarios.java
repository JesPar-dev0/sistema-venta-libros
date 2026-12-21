package me.Business.reporte;

import java.time.YearMonth;
import java.util.List;

public class ReporteUsuarios {
    private final YearMonth mes;
    private final List<DetalleUsuario> detalles;

    public ReporteUsuarios(YearMonth mes, List<DetalleUsuario> detalles) {
        this.mes = mes;
        this.detalles = List.copyOf(detalles);
    }

    public YearMonth getMes() { return mes; }
    public List<DetalleUsuario> getDetalles() { return detalles; }
}
