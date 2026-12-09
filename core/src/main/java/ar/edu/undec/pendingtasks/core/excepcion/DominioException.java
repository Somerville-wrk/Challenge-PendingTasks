package ar.edu.undec.pendingtasks.core.excepcion;

public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}
