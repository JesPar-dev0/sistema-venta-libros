package me.Model.usuario;

import java.time.LocalDateTime;

public class DireccionEnvio {
    private int id;
    private Usuario usuario;
    private String calle;
    private String distrito;
    private String ciudad;
    private String referencia;
    private boolean activo;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;

    public DireccionEnvio() {
        this.activo = true;
    }

    public DireccionEnvio(int id, Usuario usuario, String calle, String distrito, String ciudad,
                          String referencia) {
        this();
        this.id = id;
        this.usuario = usuario;
        this.calle = calle;
        this.distrito = distrito;
        this.ciudad = ciudad;
        this.referencia = referencia;
    }

    public int getId() {
        return id;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public String getCalle() {
        return calle;
    }
    public String getDistrito() {
        return distrito;
    }
    public String getCiudad() {
        return ciudad;
    }
    public String getReferencia() {
        return referencia;
    }
    public boolean isActivo() { return activo; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) {
        this.id = id;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    public void setCalle(String calle) {
        this.calle = calle;
    }
    public void setDistrito(String distrito) {
        this.distrito = distrito;
    }
    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}

