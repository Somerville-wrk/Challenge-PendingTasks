package ar.edu.undec.pendingtasks.core.casodeuso;

import java.math.BigDecimal;
import java.util.UUID;

public record InscribirEstudianteCommand(
        UUID cursoId,
        String estudianteEmail,
        String estudianteNombre,
        BigDecimal montoAbonado
) {
}
