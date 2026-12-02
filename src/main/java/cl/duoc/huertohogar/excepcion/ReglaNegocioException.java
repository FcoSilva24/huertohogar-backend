package cl.duoc.huertohogar.excepcion;

// Rompe una regla del negocio (stock, correo repetido...) -> 409.
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
