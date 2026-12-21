package me.Business.reporte;

import java.math.BigDecimal;
import java.time.Duration;

public class DetalleUsuario {
    private final int idUsuario;
    private final String nombreCompleto;
    private final String email;
    private final boolean activo;
    private final BigDecimal totalGastado;
    private final Duration tiempoTotal;
    private final String categoriaMasComprada;

    public DetalleUsuario(int idUsuario, String nombreCompleto, String email, boolean activo,
                          BigDecimal totalGastado, Duration tiempoTotal, String categoriaMasComprada) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.activo = activo;
        this.totalGastado = totalGastado;
        this.tiempoTotal = tiempoTotal;
        this.categoriaMasComprada = categoriaMasComprada;
    }

    public int getIdUsuario() { return idUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getEmail() { return email; }
    public boolean isActivo() { return activo; }
    public BigDecimal getTotalGastado() { return totalGastado; }
    public Duration getTiempoTotal() { return tiempoTotal; }
    public String getCategoriaMasComprada() { return categoriaMasComprada; }
}
