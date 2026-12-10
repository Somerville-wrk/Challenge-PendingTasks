package ar.edu.undec.pendingtasks.adapter.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record InscribirEstudianteRequest(
        @NotBlank(message = "El email del estudiante es obligatorio")
        @Email(message = "El email del estudiante no tiene un formato válido")
        String estudianteEmail,

        @NotBlank(message = "El nombre del estudiante es obligatorio")
        String estudianteNombre,

        @NotNull(message = "El monto abonado es obligatorio")
        @PositiveOrZero(message = "El monto abonado debe ser mayor o igual a cero")
        BigDecimal montoAbonado
) {
}
