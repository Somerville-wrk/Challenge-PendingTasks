package ar.edu.undec.pendingtasks.adapter.configuracion;

import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoUseCase;
import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteUseCase;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {

    @Bean
    public CrearCursoInput crearCursoInput(CursoRepositorioPort cursoRepositorioPort) {
        return new CrearCursoUseCase(cursoRepositorioPort);
    }

    @Bean
    public InscribirEstudianteInput inscribirEstudianteInput(
            CursoRepositorioPort cursoRepositorioPort,
            InscripcionRepositorioPort inscripcionRepositorioPort
    ) {
        return new InscribirEstudianteUseCase(cursoRepositorioPort, inscripcionRepositorioPort);
    }
}
