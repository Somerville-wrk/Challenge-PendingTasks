package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.dto.SolicitudTareaResponse;
import ar.edu.undec.pendingtasks.adapter.web.mapper.TaskServiceMapper;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.puerto.entrada.SolicitarCierreActaCursoInput;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/cursos/{cursoId}/cierre-acta")
public class SolicitarCierreActaCursoController {

    private final SolicitarCierreActaCursoInput solicitarCierreActaCursoInput;
    private final TaskServiceMapper taskServiceMapper;

    public SolicitarCierreActaCursoController(
            SolicitarCierreActaCursoInput solicitarCierreActaCursoInput,
            TaskServiceMapper taskServiceMapper
    ) {
        this.solicitarCierreActaCursoInput = solicitarCierreActaCursoInput;
        this.taskServiceMapper = taskServiceMapper;
    }

    @PostMapping
    public ResponseEntity<SolicitudTareaResponse> solicitarCierreActa(@PathVariable UUID cursoId) {
        PendingTask tareaEncolada = solicitarCierreActaCursoInput.ejecutar(cursoId);
        SolicitudTareaResponse respuesta = taskServiceMapper.aSolicitudResponse(tareaEncolada);

        return ResponseEntity
                .accepted()
                .location(URI.create("/api/tasks/" + tareaEncolada.getId()))
                .body(respuesta);
    }
}
