package me.Model.usuario;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Usuario {
    private int id;
    private String email;
    private String contrasenia;
    private String nombre;
    private String apellidos;
    private LocalDateTime fechaNacimiento;
    private boolean activo;
    private Rol rol;
    private Duration tiempoTotal;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Usuario() {
        this.tiempoTotal = Duration.of(0, ChronoUnit.HOURS);
        this.activo = true;
    }

    public Usuario(int id, String email, String contrasenia, String nombre, String apellidos,
                   LocalDateTime fechaNacimiento, Rol rol) {
        this();
        this.id = id;
        this.email = email;
        this.contrasenia = contrasenia;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.rol = rol;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getContrasenia() { return contrasenia; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public LocalDateTime getFechaNacimiento() { return fechaNacimiento; }
    public Rol getRol() { return rol; }
    public Duration getTiempoTotal() { return tiempoTotal; }
    public boolean isActivo() { return activo; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setContrasenia(String contrasenia) { this.contrasenia = contrasenia; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setFechaNacimiento(LocalDateTime fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public void setRol(Rol rol) { this.rol = rol; }
    public void setTiempoTotal(Duration tiempoTotal) { this.tiempoTotal = tiempoTotal; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

}
