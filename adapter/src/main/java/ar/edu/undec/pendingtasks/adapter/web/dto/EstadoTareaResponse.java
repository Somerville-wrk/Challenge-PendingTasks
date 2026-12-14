package ar.edu.undec.pendingtasks.adapter.web.dto;

import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;

import java.time.LocalDateTime;
import java.util.UUID;

public record EstadoTareaResponse(
        UUID taskId,
        TipoTarea tipo,
        UUID referenciaId,
        EstadoTarea status,
        String resultadoJson,
        String mensajeError,
        LocalDateTime creadoEn,
        LocalDateTime finalizadoEn
) {
}
