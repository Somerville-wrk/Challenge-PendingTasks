package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.CierreActaYaEnProcesoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.SolicitarCierreActaCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.TaskDispatcherPort;

import java.util.Objects;
import java.util.UUID;

public class SolicitarCierreActaCursoUseCase implements SolicitarCierreActaCursoInput {

    private final CursoRepositorioPort cursoRepositorioPort;
    private final PendingTaskRepositorioPort pendingTaskRepositorioPort;
    private final TaskDispatcherPort taskDispatcherPort;

    public SolicitarCierreActaCursoUseCase(
            CursoRepositorioPort cursoRepositorioPort,
            PendingTaskRepositorioPort pendingTaskRepositorioPort,
            TaskDispatcherPort taskDispatcherPort
    ) {
        this.cursoRepositorioPort = Objects.requireNonNull(
                cursoRepositorioPort,
                "El repositorio de cursos es obligatorio"
        );
        this.pendingTaskRepositorioPort = Objects.requireNonNull(
                pendingTaskRepositorioPort,
                "El repositorio de tareas pendientes es obligatorio"
        );
        this.taskDispatcherPort = Objects.requireNonNull(
                taskDispatcherPort,
                "El despachador de tareas es obligatorio"
        );
    }

    @Override
    public PendingTask ejecutar(UUID cursoId) {
        if (cursoId == null) {
            throw new TareaInvalidaException("El identificador del curso es obligatorio");
        }

        Curso curso = cursoRepositorioPort.buscarPorId(cursoId)
                .orElseThrow(() -> new CursoNoEncontradoException(cursoId));

        curso.validarParaCierreActa();

        if (pendingTaskRepositorioPort.existeActivaPorReferenciaYTipo(curso.getId(), TipoTarea.CIERRE_ACTA_CURSO)) {
            throw new CierreActaYaEnProcesoException(curso.getId());
        }

        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, curso.getId());
        PendingTask tareaGuardada = pendingTaskRepositorioPort.guardar(tarea);
        taskDispatcherPort.despachar(tareaGuardada.getId());

        return tareaGuardada;
    }
}
