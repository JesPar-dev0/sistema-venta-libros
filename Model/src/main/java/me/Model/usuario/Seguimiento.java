package me.Model.usuario;

import java.time.LocalDateTime;

public class Seguimiento {
    private int id;
    private Usuario seguidor;
    private Usuario seguido;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public Seguimiento() {
    }

    public Seguimiento(int id, Usuario seguidor, Usuario seguido,
                       String usuarioCreacion, LocalDateTime fechaCreacion) {
        this.id = id;
        this.seguidor = seguidor;
        this.seguido = seguido;
        this.usuarioCreacion = usuarioCreacion;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() { return id; }
    public Usuario getSeguidor() { return seguidor; }
    public Usuario getSeguido() { return seguido; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setSeguidor(Usuario seguidor) { this.seguidor = seguidor; }
    public void setSeguido(Usuario seguido) { this.seguido = seguido; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
