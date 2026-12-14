package ar.edu.undec.pendingtasks.adapter.web.dto;

import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;

import java.util.UUID;

public record SolicitudTareaResponse(
        UUID taskId,
        EstadoTarea status
) {
}
