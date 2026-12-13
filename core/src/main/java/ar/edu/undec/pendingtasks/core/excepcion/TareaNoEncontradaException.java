package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class TareaNoEncontradaException extends DominioException {

    public TareaNoEncontradaException(UUID taskId) {
        super("No se encontró la tarea con identificador: " + taskId);
    }
}
