package ar.edu.undec.pendingtasks.core.excepcion;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;

import java.util.UUID;

public class CursoNoCerrableException extends DominioException {

    public CursoNoCerrableException(UUID cursoId, EstadoCurso estado) {
        super("El curso " + cursoId + " no permite cierre de actas en estado " + estado);
    }
}
