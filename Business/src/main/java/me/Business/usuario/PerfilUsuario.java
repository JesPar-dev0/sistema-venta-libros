package me.Business.usuario;

import me.Model.usuario.Usuario;

public class PerfilUsuario {
    private final int id;
    private final String nombre;
    private final String apellidos;

    public PerfilUsuario(Usuario usuario) {
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.apellidos = usuario.getApellidos();
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
}
