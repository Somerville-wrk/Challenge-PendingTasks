package ar.edu.undec.pendingtasks.adapter.web.dto;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CursoResponse(
        UUID id,
        String codigo,
        String titulo,
        Integer cupoMaximo,
        LocalDate fechaInicio,
        EstadoCurso estado,
        BigDecimal arancel
) {
}
