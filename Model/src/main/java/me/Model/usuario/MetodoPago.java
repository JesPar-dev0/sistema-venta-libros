package me.Model.usuario;

import java.time.LocalDateTime;

public abstract class MetodoPago {
    protected int id;
    protected String titular;
    protected String proveedor;
    protected Usuario usuario;
    protected String alias;
    protected boolean activo;
    protected String usuarioCreacion;
    protected LocalDateTime fechaCreacion;

    public MetodoPago() {
        this.activo = true;
    }

    public MetodoPago(int id, String titular, String proveedor, Usuario usuario, String alias) {
        this();
        this.id = id;
        this.titular = titular;
        this.proveedor = proveedor;
        this.usuario = usuario;
        this.alias = alias;
    }

    public int getId() { return id; }
    public String getTitular() { return titular; }
    public String getProveedor() { return proveedor; }
    public Usuario getUsuario() { return usuario; }
    public String getAlias() { return alias; }
    public boolean isActivo() { return activo; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public void setId(int id) { this.id = id; }
    public void setTitular(String titular) { this.titular = titular; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setAlias(String alias) { this.alias = alias; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public abstract boolean validarEstado();
}
