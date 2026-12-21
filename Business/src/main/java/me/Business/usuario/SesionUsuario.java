package me.Business.usuario;

import me.Model.usuario.Usuario;

import java.time.Duration;
import java.time.LocalDateTime;

public class SesionUsuario {
    private final Usuario usuario;
    private final LocalDateTime fechaInicio;
    private final long inicio;
    private boolean cerrada;

    SesionUsuario(Usuario usuario) {
        this.usuario = UsuarioBusiness.sinContrasenia(usuario);
        this.fechaInicio = LocalDateTime.now();
        this.inicio = System.nanoTime();
    }

    public Usuario getUsuario() { return UsuarioBusiness.sinContrasenia(usuario); }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public synchronized boolean isCerrada() { return cerrada; }

    Duration duracion() { return Duration.ofNanos(Math.max(0, System.nanoTime() - inicio)); }
    void cerrar() { this.cerrada = true; }
}
