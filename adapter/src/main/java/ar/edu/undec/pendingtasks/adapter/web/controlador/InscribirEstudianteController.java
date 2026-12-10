package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.dto.InscribirEstudianteRequest;
import ar.edu.undec.pendingtasks.adapter.web.dto.InscripcionResponse;
import ar.edu.undec.pendingtasks.adapter.web.mapper.InscripcionServiceMapper;
import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteCommand;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/cursos/{cursoId}/inscripciones")
public class InscribirEstudianteController {

    private final InscribirEstudianteInput inscribirEstudianteInput;
    private final InscripcionServiceMapper inscripcionServiceMapper;

    public InscribirEstudianteController(
            InscribirEstudianteInput inscribirEstudianteInput,
            InscripcionServiceMapper inscripcionServiceMapper
    ) {
        this.inscribirEstudianteInput = inscribirEstudianteInput;
        this.inscripcionServiceMapper = inscripcionServiceMapper;
    }

    @PostMapping
    public ResponseEntity<InscripcionResponse> inscribirEstudiante(
            @PathVariable UUID cursoId,
            @Valid @RequestBody InscribirEstudianteRequest request
    ) {
        InscribirEstudianteCommand comando = inscripcionServiceMapper.aComando(cursoId, request);
        Inscripcion inscripcionCreada = inscribirEstudianteInput.ejecutar(comando);
        InscripcionResponse respuesta = inscripcionServiceMapper.aRespuesta(inscripcionCreada);

        return ResponseEntity
                .created(URI.create("/api/cursos/" + cursoId + "/inscripciones/" + inscripcionCreada.getId()))
                .body(respuesta);
    }
}
