package ar.edu.undec.pendingtasks.core.excepcion;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;

import java.util.UUID;

public class CursoNoInscribibleException extends DominioException {

    public CursoNoInscribibleException(UUID cursoId, EstadoCurso estado) {
        super("El curso " + cursoId + " no admite inscripciones en estado " + estado);
    }
}
