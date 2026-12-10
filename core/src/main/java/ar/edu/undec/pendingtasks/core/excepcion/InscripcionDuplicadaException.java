package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class InscripcionDuplicadaException extends DominioException {

    public InscripcionDuplicadaException(UUID cursoId, String estudianteEmail) {
        super("El estudiante " + estudianteEmail + " ya posee una inscripción activa en el curso " + cursoId);
    }
}
