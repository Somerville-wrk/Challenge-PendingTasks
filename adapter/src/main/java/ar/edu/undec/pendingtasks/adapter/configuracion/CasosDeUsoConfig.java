package ar.edu.undec.pendingtasks.adapter.configuracion;

import ar.edu.undec.pendingtasks.core.casodeuso.ConsultarEstadoTareaUseCase;
import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoUseCase;
import ar.edu.undec.pendingtasks.core.casodeuso.EjecutarProcesamientoTareaUseCase;
import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteUseCase;
import ar.edu.undec.pendingtasks.core.casodeuso.SolicitarCierreActaCursoUseCase;
import ar.edu.undec.pendingtasks.core.puerto.entrada.ConsultarEstadoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.entrada.EjecutarProcesamientoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import ar.edu.undec.pendingtasks.core.puerto.entrada.SolicitarCierreActaCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.SerializadorResultadoPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.TaskDispatcherPort;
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

    @Bean
    public EjecutarProcesamientoTareaInput ejecutarProcesamientoTareaInput(
            PendingTaskRepositorioPort pendingTaskRepositorioPort,
            CursoRepositorioPort cursoRepositorioPort,
            InscripcionRepositorioPort inscripcionRepositorioPort,
            SerializadorResultadoPort serializadorResultadoPort
    ) {
        return new EjecutarProcesamientoTareaUseCase(
                pendingTaskRepositorioPort,
                cursoRepositorioPort,
                inscripcionRepositorioPort,
                serializadorResultadoPort
        );
    }

    @Bean
    public SolicitarCierreActaCursoInput solicitarCierreActaCursoInput(
            CursoRepositorioPort cursoRepositorioPort,
            PendingTaskRepositorioPort pendingTaskRepositorioPort,
            TaskDispatcherPort taskDispatcherPort
    ) {
        return new SolicitarCierreActaCursoUseCase(
                cursoRepositorioPort,
                pendingTaskRepositorioPort,
                taskDispatcherPort
        );
    }

    @Bean
    public ConsultarEstadoTareaInput consultarEstadoTareaInput(
            PendingTaskRepositorioPort pendingTaskRepositorioPort
    ) {
        return new ConsultarEstadoTareaUseCase(pendingTaskRepositorioPort);
    }
}
