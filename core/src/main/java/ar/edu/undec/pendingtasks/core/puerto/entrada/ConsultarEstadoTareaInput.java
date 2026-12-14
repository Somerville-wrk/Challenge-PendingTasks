package ar.edu.undec.pendingtasks.core.puerto.entrada;

import ar.edu.undec.pendingtasks.core.dominio.PendingTask;

import java.util.UUID;

public interface ConsultarEstadoTareaInput {

    PendingTask ejecutar(UUID taskId);
}
