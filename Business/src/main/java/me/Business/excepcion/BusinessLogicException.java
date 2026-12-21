package me.Business.excepcion;

public class BusinessLogicException extends RuntimeException {
    public BusinessLogicException(String mensaje) { super(mensaje); }
    public BusinessLogicException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
