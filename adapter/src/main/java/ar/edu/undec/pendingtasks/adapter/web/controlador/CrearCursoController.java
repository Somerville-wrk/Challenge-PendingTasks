package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.dto.CrearCursoRequest;
import ar.edu.undec.pendingtasks.adapter.web.dto.CursoResponse;
import ar.edu.undec.pendingtasks.adapter.web.mapper.CursoServiceMapper;
import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoCommand;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/cursos")
public class CrearCursoController {

    private final CrearCursoInput crearCursoInput;
    private final CursoServiceMapper cursoServiceMapper;

    public CrearCursoController(
            CrearCursoInput crearCursoInput,
            CursoServiceMapper cursoServiceMapper
    ) {
        this.crearCursoInput = crearCursoInput;
        this.cursoServiceMapper = cursoServiceMapper;
    }

    @PostMapping
    public ResponseEntity<CursoResponse> crearCurso(@Valid @RequestBody CrearCursoRequest request) {
        CrearCursoCommand comando = cursoServiceMapper.aComando(request);
        Curso cursoCreado = crearCursoInput.ejecutar(comando);
        CursoResponse respuesta = cursoServiceMapper.aRespuesta(cursoCreado);

        return ResponseEntity
                .created(URI.create("/api/cursos/" + cursoCreado.getId()))
                .body(respuesta);
    }
}
