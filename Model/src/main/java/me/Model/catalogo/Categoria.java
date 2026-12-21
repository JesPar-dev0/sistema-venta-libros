package me.Model.catalogo;

import me.Model.usuario.Usuario;

import java.time.LocalDateTime;

public class Categoria {
    private int id;
    private String nombre;
    private String descripcion;
    private boolean activo;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Categoria() {
        this.activo = true;
    }

    public Categoria(int id, String nombre, String descripcion) {
        this();
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public boolean isActivo() { return activo; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) {
        this.id = id;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}

