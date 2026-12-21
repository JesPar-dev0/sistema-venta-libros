package me.Business;

import me.Business.excepcion.ValidacionException;

public final class Validaciones {
    private Validaciones() {
    }

    public static void requerir(boolean condicion, String mensaje) {
        if (!condicion) throw new ValidacionException(mensaje);
    }

    public static void id(int id, String nombre) {
        requerir(id > 0, nombre + " debe ser un identificador válido.");
    }

    public static String texto(String valor, String nombre, int longitudMaxima) {
        requerir(valor != null && !valor.trim().isEmpty(), nombre + " es obligatorio.");
        String texto = valor.trim();
        requerir(texto.length() <= longitudMaxima, nombre + " excede la longitud permitida.");
        return texto;
    }

    public static void paginacion(int limite, int pagina) {
        requerir(limite > 0 && limite <= 100, "El límite debe estar entre 1 y 100.");
        requerir(pagina > 0 && (long) (pagina - 1) * limite <= Integer.MAX_VALUE,
                "La página debe ser válida.");
    }

    public static void importe(double importe, String nombre, boolean permiteCero) {
        requerir(Double.isFinite(importe) && (permiteCero ? importe >= 0 : importe > 0)
                && importe <= 999999999999.99, nombre + " debe ser un importe válido.");
    }
}
