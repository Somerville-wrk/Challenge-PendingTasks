package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearCursoCommand(
        String codigo,
        String titulo,
        Integer cupoMaximo,
        LocalDate fechaInicio,
        BigDecimal arancel,
        EstadoCurso estado
) {
}
