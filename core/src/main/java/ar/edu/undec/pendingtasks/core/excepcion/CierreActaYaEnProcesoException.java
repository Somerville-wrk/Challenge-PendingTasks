package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class CierreActaYaEnProcesoException extends DominioException {

    public CierreActaYaEnProcesoException(UUID cursoId) {
        super("Ya existe un cierre de acta pendiente o en procesamiento para el curso: " + cursoId);
    }
}
