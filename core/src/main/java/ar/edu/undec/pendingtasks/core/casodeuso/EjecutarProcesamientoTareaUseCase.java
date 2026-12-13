package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.ResumenCierreActa;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.EjecutarProcesamientoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.SerializadorResultadoPort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class EjecutarProcesamientoTareaUseCase implements EjecutarProcesamientoTareaInput {

    private final PendingTaskRepositorioPort pendingTaskRepositorioPort;
    private final CursoRepositorioPort cursoRepositorioPort;
    private final InscripcionRepositorioPort inscripcionRepositorioPort;
    private final SerializadorResultadoPort serializadorResultadoPort;

    public EjecutarProcesamientoTareaUseCase(
            PendingTaskRepositorioPort pendingTaskRepositorioPort,
            CursoRepositorioPort cursoRepositorioPort,
            InscripcionRepositorioPort inscripcionRepositorioPort,
            SerializadorResultadoPort serializadorResultadoPort
    ) {
        this.pendingTaskRepositorioPort = Objects.requireNonNull(
                pendingTaskRepositorioPort,
                "El repositorio de tareas pendientes es obligatorio"
        );
        this.cursoRepositorioPort = Objects.requireNonNull(
                cursoRepositorioPort,
                "El repositorio de cursos es obligatorio"
        );
        this.inscripcionRepositorioPort = Objects.requireNonNull(
                inscripcionRepositorioPort,
                "El repositorio de inscripciones es obligatorio"
        );
        this.serializadorResultadoPort = Objects.requireNonNull(
                serializadorResultadoPort,
                "El serializador de resultados es obligatorio"
        );
    }

    @Override
    public void ejecutar(UUID taskId) {
        if (taskId == null) {
            throw new TareaInvalidaException("El identificador de la tarea es obligatorio");
        }

        PendingTask tarea = pendingTaskRepositorioPort.buscarPorId(taskId)
                .orElseThrow(() -> new TareaNoEncontradaException(taskId));

        tarea.iniciarProcesamiento();
        pendingTaskRepositorioPort.guardar(tarea);

        try {
            Curso curso = cursoRepositorioPort.buscarPorId(tarea.getReferenciaId())
                    .orElseThrow(() -> new CursoNoEncontradoException(tarea.getReferenciaId()));

            List<Inscripcion> confirmadas = inscripcionRepositorioPort.buscarConfirmadasPorCurso(curso.getId());
            BigDecimal totalRecaudado = confirmadas.stream()
                    .map(Inscripcion::getMontoAbonado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            curso.finalizar();
            cursoRepositorioPort.guardar(curso);

            ResumenCierreActa resumen = new ResumenCierreActa(
                    curso.getId(),
                    curso.getCodigo(),
                    confirmadas.size(),
                    totalRecaudado
            );
            String resultadoJson = serializadorResultadoPort.serializar(resumen);

            tarea.completar(resultadoJson);
            pendingTaskRepositorioPort.guardar(tarea);
        } catch (Exception excepcion) {
            tarea.fallar(excepcion.getMessage());
            pendingTaskRepositorioPort.guardar(tarea);
        }
    }
}
