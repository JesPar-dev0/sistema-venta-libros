package me.Business.venta;

import me.Model.usuario.DireccionEnvio;
import me.Model.venta.Item;

import java.util.List;

public class ResumenCompra {
    private final List<Item> items;
    private final DireccionEnvio direccionEnvio;
    private final double total;
    private final int cantidad;

    public ResumenCompra(List<Item> items, DireccionEnvio direccionEnvio, double total, int cantidad) {
        this.items = List.copyOf(items);
        this.direccionEnvio = direccionEnvio;
        this.total = total;
        this.cantidad = cantidad;
    }

    public List<Item> getItems() { return items; }
    public DireccionEnvio getDireccionEnvio() { return direccionEnvio; }
    public double getTotal() { return total; }
    public int getCantidad() { return cantidad; }
}
