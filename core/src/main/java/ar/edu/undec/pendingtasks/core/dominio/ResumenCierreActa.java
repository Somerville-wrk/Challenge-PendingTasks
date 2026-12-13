package ar.edu.undec.pendingtasks.core.dominio;

import java.math.BigDecimal;
import java.util.UUID;

public record ResumenCierreActa(
        UUID cursoId,
        String cursoCodigo,
        long alumnosRegulares,
        BigDecimal totalRecaudado
) {
}
