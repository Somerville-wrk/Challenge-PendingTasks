package ar.edu.undec.pendingtasks.adapter.web.dto;

import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InscripcionResponse(
        UUID id,
        UUID cursoId,
        String cursoCodigo,
        String estudianteEmail,
        String estudianteNombre,
        LocalDateTime fechaInscripcion,
        EstadoInscripcion estado,
        BigDecimal montoAbonado
) {
}
