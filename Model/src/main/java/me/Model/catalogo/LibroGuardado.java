package me.Model.catalogo;

import me.Model.usuario.Usuario;

import java.time.LocalDateTime;

public class LibroGuardado {
    private int id;
    private Usuario usuario;
    private Libro libro;
    private boolean favorito;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public LibroGuardado() {
    }

    public LibroGuardado(int id, Usuario usuario, Libro libro, boolean favorito,
                        String usuarioCreacion, LocalDateTime fechaCreacion) {
        this.id = id;
        this.usuario = usuario;
        this.libro = libro;
        this.favorito = favorito;
        this.usuarioCreacion = usuarioCreacion;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Libro getLibro() { return libro; }
    public boolean isFavorito() { return favorito; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setLibro(Libro libro) { this.libro = libro; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
