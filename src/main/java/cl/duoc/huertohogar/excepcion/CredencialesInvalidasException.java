package cl.duoc.huertohogar.excepcion;

// Login o token de renovacion invalido -> 401.
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
