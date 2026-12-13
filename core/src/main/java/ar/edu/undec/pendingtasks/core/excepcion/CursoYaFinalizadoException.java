package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class CursoYaFinalizadoException extends DominioException {

    public CursoYaFinalizadoException(UUID cursoId) {
        super("El curso " + cursoId + " ya se encuentra finalizado");
    }
}
