package me.Business.excepcion;

public class StockInsuficienteException extends BusinessLogicException {
    public StockInsuficienteException(String mensaje) { super(mensaje); }
}
