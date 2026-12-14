package ar.edu.undec.pendingtasks.adapter.persistencia.mapper;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.PendingTaskEntity;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import org.springframework.stereotype.Component;

@Component
public class PendingTaskDataMapper {

    public PendingTaskEntity aEntidad(PendingTask tarea) {
        return new PendingTaskEntity(
                tarea.getId(),
                tarea.getTipo(),
                tarea.getReferenciaId(),
                tarea.getEstado(),
                tarea.getMensajeError(),
                tarea.getResultadoJson(),
                tarea.getCreadoEn(),
                tarea.getFinalizadoEn()
        );
    }

    public PendingTask aDominio(PendingTaskEntity entidad) {
        return PendingTask.reconstituir(
                entidad.getId(),
                entidad.getTipo(),
                entidad.getReferenciaId(),
                entidad.getEstado(),
                entidad.getMensajeError(),
                entidad.getResultadoJson(),
                entidad.getCreadoEn(),
                entidad.getFinalizadoEn()
        );
    }
}
