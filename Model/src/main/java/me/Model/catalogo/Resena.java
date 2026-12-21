package me.Model.catalogo;

import me.Model.usuario.Usuario;

import java.time.LocalDateTime;

public class Resena {
    private int id;
    private int puntuacion;
    private String comentario;
    private LocalDateTime fecha;
    private Libro libro;
    private Usuario usuario;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Resena() {
        this.fecha = LocalDateTime.now();
    }

    public Resena(int id, int puntuacion, String comentario, Libro libro, Usuario usuario) {
        this();
        this.id = id;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.libro = libro;
        this.usuario = usuario;
    }

    public int getId() {
        return id;
    }
    public int getPuntuacion() {
        return puntuacion;
    }
    public String getComentario() {
        return comentario;
    }
    public LocalDateTime getFecha() {
        return fecha;
    }
    public Libro getLibro() {
        return libro;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) {
        this.id = id;
    }
    public void setPuntuacion(int puntuacion) { if (puntuacion >= 1 && puntuacion <= 5) this.puntuacion = puntuacion; }
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    public void setLibro(Libro libro) {
        this.libro = libro;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
