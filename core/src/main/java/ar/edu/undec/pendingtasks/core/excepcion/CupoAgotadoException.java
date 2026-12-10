package ar.edu.undec.pendingtasks.core.excepcion;

import java.util.UUID;

public class CupoAgotadoException extends DominioException {

    public CupoAgotadoException(UUID cursoId, Integer cupoMaximo) {
        super("El curso " + cursoId + " alcanzó su cupo máximo de " + cupoMaximo + " estudiantes");
    }
}
