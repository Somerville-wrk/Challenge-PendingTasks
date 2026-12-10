package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class CursoNoEncontradoException extends DominioException {

    public CursoNoEncontradoException(UUID cursoId) {
        super("No se encontró el curso con identificador: " + cursoId);
    }
}
