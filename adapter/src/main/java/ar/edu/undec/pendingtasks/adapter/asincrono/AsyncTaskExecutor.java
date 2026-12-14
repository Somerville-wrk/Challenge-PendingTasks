package ar.edu.undec.pendingtasks.adapter.asincrono;

import ar.edu.undec.pendingtasks.core.puerto.entrada.EjecutarProcesamientoTareaInput;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AsyncTaskExecutor {

    private final EjecutarProcesamientoTareaInput ejecutarProcesamientoTareaInput;

    public AsyncTaskExecutor(EjecutarProcesamientoTareaInput ejecutarProcesamientoTareaInput) {
        this.ejecutarProcesamientoTareaInput = ejecutarProcesamientoTareaInput;
    }

    @Async("pendingTaskExecutor")
    public void ejecutarEnSegundoPlano(UUID taskId) {
        ejecutarProcesamientoTareaInput.ejecutar(taskId);
    }
}
