package ar.edu.undec.pendingtasks.adapter.web.mapper;

import ar.edu.undec.pendingtasks.adapter.web.dto.CrearCursoRequest;
import ar.edu.undec.pendingtasks.adapter.web.dto.CursoResponse;
import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoCommand;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoServiceMapper {

    public CrearCursoCommand aComando(CrearCursoRequest request) {
        return new CrearCursoCommand(
                request.codigo(),
                request.titulo(),
                request.cupoMaximo(),
                request.fechaInicio(),
                request.arancel(),
                request.estado()
        );
    }

    public CursoResponse aRespuesta(Curso curso) {
        return new CursoResponse(
                curso.getId(),
                curso.getCodigo(),
                curso.getTitulo(),
                curso.getCupoMaximo(),
                curso.getFechaInicio(),
                curso.getEstado(),
                curso.getArancel()
        );
    }
}
