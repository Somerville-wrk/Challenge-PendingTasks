package ar.edu.undec.pendingtasks.core.puerto.salida;

import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;

import java.util.Optional;
import java.util.UUID;

public interface PendingTaskRepositorioPort {

    PendingTask guardar(PendingTask tarea);

    Optional<PendingTask> buscarPorId(UUID id);

    boolean existeActivaPorReferenciaYTipo(UUID referenciaId, TipoTarea tipo);
}
