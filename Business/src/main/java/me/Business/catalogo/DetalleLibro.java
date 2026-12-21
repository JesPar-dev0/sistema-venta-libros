package me.Business.catalogo;

import me.Model.catalogo.Libro;
import me.Model.catalogo.Resena;

import java.util.List;

public class DetalleLibro {
    private final Libro libro;
    private final List<Resena> resenas;

    public DetalleLibro(Libro libro, List<Resena> resenas) {
        this.libro = libro;
        this.resenas = List.copyOf(resenas);
    }

    public Libro getLibro() { return libro; }
    public List<Resena> getResenas() { return resenas; }
}
