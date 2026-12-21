package me.App;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import me.Model.catalogo.Categoria;
import me.Model.catalogo.Libro;
import me.Model.usuario.DireccionEnvio;
import me.Model.usuario.Rol;
import me.Model.usuario.TarjetaBancaria;
import me.Model.usuario.Usuario;
import me.Model.venta.Carrito;
import me.Model.venta.Pago;
import me.Model.venta.Pedido;
import me.Model.venta.TipoTarjeta;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Prueba del modelo de negocio BookShop ===");
        Usuario cliente = new Usuario(1, "rodrigo@mail.com", "hash_rodrigo", "Rodrigo",
                "Altamirano", LocalDateTime.of(2004, 7, 16, 0, 0), Rol.CLIENTE);
        Usuario admin = new Usuario(2, "admin@mail.com", "hash_admin", "Admin",
                "Sistema", LocalDateTime.of(1988, 1, 20, 12, 0), Rol.ADMIN);
        DireccionEnvio direccion = new DireccionEnvio(1, cliente, "Av. Ayacucho 320", "Cercado de Lima",
                "Lima", "Atras del ministerio de trasnportes y comunicaciones");
        TarjetaBancaria tarjeta = new TarjetaBancaria(1, cliente.getNombre() + " " + cliente.getApellidos(),
                "Visa", cliente, "rodrigo-visa", "**** **** **** 4581",
                LocalDate.now().plusYears(3), TipoTarjeta.DEBITO);
        Categoria categoriaTecnologia = new Categoria(1, "Tecnología",
                "Libros técnicos y de programación");
        Categoria categoriaFantasia = new Categoria(2, "Fantasia", "Narrativa y aventura fantastica");
        Libro libro1 = new Libro(1, "Clean Code", "Robert C. Martin", 120.00, 15,
                categoriaTecnologia, "Guía para escribir software mantenible y legible.", "Pearson",
                "Editorial Tec", "9780132350884", 2022, 464, 0.650, 23.00,
                17.50, null, null);
        Libro libro2 = new Libro(2, "El Hobbit", "J.R.R. Tolkien", 60.00, 20,
                categoriaFantasia, "Una aventura épica con magia, valor y amistad.", "Minotauro",
                "Editorial Fantasía", "9788445007603", 2018, 310, 0.600,
                22.00, 15.80, "Terra Media", 1);
        Carrito carrito = new Carrito(cliente, new ArrayList<>());
        carrito.agregarItem(libro1, 1);
        carrito.agregarItem(libro2, 2);
        System.out.println("Usuario: " + cliente.getNombre() + " " + cliente.getApellidos());
        System.out.println("Dirección: " + direccion.getCalle() + ", " + direccion.getCiudad());
        System.out.println("Total del carrito: S/. " + carrito.getTotal());
        System.out.println("Cantidad total de libros: " + carrito.getCantidad());
        Pedido pedido = new Pedido(1, cliente, carrito, direccion);
        Pago pago = new Pago(1, pedido, tarjeta);
        System.out.println("Estado del pedido: " + pedido.getEstado());
        System.out.println("Código de seguimiento: " + pedido.getCodigoSeguimiento());
        System.out.println("Monto pagado: S/. " + pago.getMonto());
        System.out.println("Transacción: " + pago.getTransaccionId());
        System.out.println("Método de pago válido: " + tarjeta.validarEstado());
        System.out.println("=== Prueba finalizada correctamente ===");
    }
}
