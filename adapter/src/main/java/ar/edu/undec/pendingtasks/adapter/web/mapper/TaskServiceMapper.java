package ar.edu.undec.pendingtasks.adapter.web.mapper;

import ar.edu.undec.pendingtasks.adapter.web.dto.EstadoTareaResponse;
import ar.edu.undec.pendingtasks.adapter.web.dto.SolicitudTareaResponse;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import org.springframework.stereotype.Component;

@Component
public class TaskServiceMapper {

    public SolicitudTareaResponse aSolicitudResponse(PendingTask tarea) {
        return new SolicitudTareaResponse(
                tarea.getId(),
                tarea.getEstado()
        );
    }

    public EstadoTareaResponse aEstadoResponse(PendingTask tarea) {
        return new EstadoTareaResponse(
                tarea.getId(),
                tarea.getTipo(),
                tarea.getReferenciaId(),
                tarea.getEstado(),
                tarea.getResultadoJson(),
                tarea.getMensajeError(),
                tarea.getCreadoEn(),
                tarea.getFinalizadoEn()
        );
    }
}
