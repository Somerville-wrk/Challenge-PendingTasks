package ar.edu.undec.pendingtasks.core.excepcion;

public class CursoDuplicadoException extends DominioException {

    public CursoDuplicadoException(String codigo) {
        super("Ya existe un curso registrado con el código: " + codigo);
    }
}
