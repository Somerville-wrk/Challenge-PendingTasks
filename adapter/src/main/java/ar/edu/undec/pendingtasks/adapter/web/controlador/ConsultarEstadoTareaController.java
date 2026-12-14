package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.dto.EstadoTareaResponse;
import ar.edu.undec.pendingtasks.adapter.web.mapper.TaskServiceMapper;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.puerto.entrada.ConsultarEstadoTareaInput;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/tasks/{taskId}")
public class ConsultarEstadoTareaController {

    private final ConsultarEstadoTareaInput consultarEstadoTareaInput;
    private final TaskServiceMapper taskServiceMapper;

    public ConsultarEstadoTareaController(
            ConsultarEstadoTareaInput consultarEstadoTareaInput,
            TaskServiceMapper taskServiceMapper
    ) {
        this.consultarEstadoTareaInput = consultarEstadoTareaInput;
        this.taskServiceMapper = taskServiceMapper;
    }

    @GetMapping
    public ResponseEntity<EstadoTareaResponse> consultarEstado(@PathVariable UUID taskId) {
        PendingTask tarea = consultarEstadoTareaInput.ejecutar(taskId);
        return ResponseEntity.ok(taskServiceMapper.aEstadoResponse(tarea));
    }
}
