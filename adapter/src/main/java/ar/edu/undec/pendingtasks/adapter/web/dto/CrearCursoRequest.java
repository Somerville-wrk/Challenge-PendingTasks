package ar.edu.undec.pendingtasks.adapter.web.dto;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearCursoRequest(
        @NotBlank(message = "El código del curso es obligatorio")
        @Pattern(regexp = "^CUR-\\d{3}$", message = "El código del curso debe respetar el formato CUR-001")
        String codigo,

        @NotBlank(message = "El título del curso es obligatorio")
        String titulo,

        @NotNull(message = "El cupo máximo del curso es obligatorio")
        @Positive(message = "El cupo máximo del curso debe ser mayor a cero")
        Integer cupoMaximo,

        @NotNull(message = "La fecha de inicio del curso es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "El arancel del curso es obligatorio")
        @PositiveOrZero(message = "El arancel del curso debe ser mayor o igual a cero")
        BigDecimal arancel,

        EstadoCurso estado
) {
}
