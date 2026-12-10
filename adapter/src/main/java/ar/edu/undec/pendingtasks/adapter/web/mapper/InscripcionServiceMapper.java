package ar.edu.undec.pendingtasks.adapter.web.mapper;

import ar.edu.undec.pendingtasks.adapter.web.dto.InscribirEstudianteRequest;
import ar.edu.undec.pendingtasks.adapter.web.dto.InscripcionResponse;
import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteCommand;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InscripcionServiceMapper {

    public InscribirEstudianteCommand aComando(UUID cursoId, InscribirEstudianteRequest request) {
        return new InscribirEstudianteCommand(
                cursoId,
                request.estudianteEmail(),
                request.estudianteNombre(),
                request.montoAbonado()
        );
    }

    public InscripcionResponse aRespuesta(Inscripcion inscripcion) {
        return new InscripcionResponse(
                inscripcion.getId(),
                inscripcion.getCurso().getId(),
                inscripcion.getCurso().getCodigo(),
                inscripcion.getEstudianteEmail(),
                inscripcion.getEstudianteNombre(),
                inscripcion.getFechaInscripcion(),
                inscripcion.getEstado(),
                inscripcion.getMontoAbonado()
        );
    }
}
