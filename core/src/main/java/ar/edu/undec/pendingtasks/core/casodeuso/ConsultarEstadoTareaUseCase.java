package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.ConsultarEstadoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;

import java.util.Objects;
import java.util.UUID;

public class ConsultarEstadoTareaUseCase implements ConsultarEstadoTareaInput {

    private final PendingTaskRepositorioPort pendingTaskRepositorioPort;

    public ConsultarEstadoTareaUseCase(PendingTaskRepositorioPort pendingTaskRepositorioPort) {
        this.pendingTaskRepositorioPort = Objects.requireNonNull(
                pendingTaskRepositorioPort,
                "El repositorio de tareas pendientes es obligatorio"
        );
    }

    @Override
    public PendingTask ejecutar(UUID taskId) {
        if (taskId == null) {
            throw new TareaInvalidaException("El identificador de la tarea es obligatorio");
        }

        return pendingTaskRepositorioPort.buscarPorId(taskId)
                .orElseThrow(() -> new TareaNoEncontradaException(taskId));
    }
}
