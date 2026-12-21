package me.Business.venta;

import me.Business.Validaciones;
import me.Business.excepcion.PagoRechazadoException;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

public class PagoSimulado {
    private final double probabilidadFallo;
    private final DoubleSupplier aleatorio;

    public PagoSimulado() {
        this(0.10, () -> ThreadLocalRandom.current().nextDouble());
    }

    public PagoSimulado(double probabilidadFallo, DoubleSupplier aleatorio) {
        Validaciones.requerir(Double.isFinite(probabilidadFallo) && probabilidadFallo >= 0 &&
                probabilidadFallo <= 1, "La probabilidad de fallo debe estar entre 0 y 1.");
        Validaciones.requerir(aleatorio != null, "Se requiere una fuente aleatoria.");
        this.probabilidadFallo = probabilidadFallo;
        this.aleatorio = aleatorio;
    }

    public void procesar() {
        double valor = aleatorio.getAsDouble();
        Validaciones.requerir(Double.isFinite(valor) && valor >= 0 && valor < 1,
                "El valor aleatorio no es válido.");
        if (valor < probabilidadFallo) throw new PagoRechazadoException("El pago fue rechazado. Puedes intentarlo otra vez.");
    }
}
