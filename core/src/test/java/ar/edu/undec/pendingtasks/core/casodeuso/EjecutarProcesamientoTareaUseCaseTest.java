package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.ResumenCierreActa;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.excepcion.TransicionTareaInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.EjecutarProcesamientoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.SerializadorResultadoPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EjecutarProcesamientoTareaUseCaseTest {

    @Mock
    private PendingTaskRepositorioPort pendingTaskRepositorioPort;

    @Mock
    private CursoRepositorioPort cursoRepositorioPort;

    @Mock
    private InscripcionRepositorioPort inscripcionRepositorioPort;

    @Mock
    private SerializadorResultadoPort serializadorResultadoPort;

    private EjecutarProcesamientoTareaInput ejecutarProcesamientoTareaUseCase;

    @BeforeEach
    void setUp() {
        ejecutarProcesamientoTareaUseCase = new EjecutarProcesamientoTareaUseCase(
                pendingTaskRepositorioPort,
                cursoRepositorioPort,
                inscripcionRepositorioPort,
                serializadorResultadoPort
        );
    }

    private Curso crearCursoEnCurso() {
        return Curso.factory(
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                new BigDecimal("15000.00"),
                EstadoCurso.EN_CURSO
        );
    }

    @Test
    void debeProcesarTareaExitosamenteTransicionandoPendingAProcessingYCompleted() {
        Curso curso = crearCursoEnCurso();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, curso.getId());
        Inscripcion inscripcion1 = Inscripcion.factory(
                curso, "ana@undec.edu.ar", "Ana García", new BigDecimal("15000.00"));
        Inscripcion inscripcion2 = Inscripcion.factory(
                curso, "luis@undec.edu.ar", "Luis Gómez", new BigDecimal("15000.00"));
        String resultadoJsonEsperado = "{\"cursoId\":\"" + curso.getId()
                + "\",\"cursoCodigo\":\"CUR-001\",\"alumnosRegulares\":2,\"totalRecaudado\":30000.00}";

        List<EstadoTarea> estadosPersistidos = new ArrayList<>();
        when(pendingTaskRepositorioPort.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));
        when(pendingTaskRepositorioPort.guardar(any(PendingTask.class))).thenAnswer(invocacion -> {
            PendingTask guardada = invocacion.getArgument(0);
            estadosPersistidos.add(guardada.getEstado());
            return guardada;
        });
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.buscarConfirmadasPorCurso(curso.getId()))
                .thenReturn(List.of(inscripcion1, inscripcion2));
        when(cursoRepositorioPort.guardar(any(Curso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(serializadorResultadoPort.serializar(any(ResumenCierreActa.class))).thenReturn(resultadoJsonEsperado);

        ejecutarProcesamientoTareaUseCase.ejecutar(tarea.getId());

        InOrder orden = inOrder(
                pendingTaskRepositorioPort,
                cursoRepositorioPort,
                inscripcionRepositorioPort,
                serializadorResultadoPort
        );
        orden.verify(pendingTaskRepositorioPort).buscarPorId(tarea.getId());
        orden.verify(pendingTaskRepositorioPort).guardar(tarea);
        orden.verify(cursoRepositorioPort).buscarPorId(curso.getId());
        orden.verify(inscripcionRepositorioPort).buscarConfirmadasPorCurso(curso.getId());
        orden.verify(cursoRepositorioPort).guardar(curso);
        ArgumentCaptor<ResumenCierreActa> resumenCaptor = ArgumentCaptor.forClass(ResumenCierreActa.class);
        orden.verify(serializadorResultadoPort).serializar(resumenCaptor.capture());
        orden.verify(pendingTaskRepositorioPort).guardar(tarea);

        assertEquals(List.of(EstadoTarea.PROCESSING, EstadoTarea.COMPLETED), estadosPersistidos);
        assertEquals(EstadoCurso.FINALIZADO, curso.getEstado());
        assertEquals(EstadoTarea.COMPLETED, tarea.getEstado());
        assertEquals(resultadoJsonEsperado, tarea.getResultadoJson());
        assertNull(tarea.getMensajeError());
        assertNotNull(tarea.getFinalizadoEn());

        ResumenCierreActa resumen = resumenCaptor.getValue();
        assertEquals(curso.getId(), resumen.cursoId());
        assertEquals("CUR-001", resumen.cursoCodigo());
        assertEquals(2L, resumen.alumnosRegulares());
        assertEquals(0, new BigDecimal("30000.00").compareTo(resumen.totalRecaudado()));
    }

    @Test
    void debeConsolidarTotalRecaudadoCeroCuandoNoHayInscripcionesConfirmadas() {
        Curso curso = crearCursoEnCurso();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, curso.getId());

        when(pendingTaskRepositorioPort.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));
        when(pendingTaskRepositorioPort.guardar(any(PendingTask.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.buscarConfirmadasPorCurso(curso.getId())).thenReturn(List.of());
        when(cursoRepositorioPort.guardar(any(Curso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(serializadorResultadoPort.serializar(any(ResumenCierreActa.class)))
                .thenReturn("{\"alumnosRegulares\":0,\"totalRecaudado\":0}");

        ejecutarProcesamientoTareaUseCase.ejecutar(tarea.getId());

        ArgumentCaptor<ResumenCierreActa> resumenCaptor = ArgumentCaptor.forClass(ResumenCierreActa.class);
        verify(serializadorResultadoPort).serializar(resumenCaptor.capture());
        assertEquals(0L, resumenCaptor.getValue().alumnosRegulares());
        assertEquals(0, BigDecimal.ZERO.compareTo(resumenCaptor.getValue().totalRecaudado()));
        assertEquals(EstadoTarea.COMPLETED, tarea.getEstado());
    }

    @Test
    void debeMarcarTareaEnFailedYRegistrarMensajeErrorCuandoOcurreUnaExcepcionInterna() {
        Curso curso = crearCursoEnCurso();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, curso.getId());

        List<EstadoTarea> estadosPersistidos = new ArrayList<>();
        when(pendingTaskRepositorioPort.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));
        when(pendingTaskRepositorioPort.guardar(any(PendingTask.class))).thenAnswer(invocacion -> {
            PendingTask guardada = invocacion.getArgument(0);
            estadosPersistidos.add(guardada.getEstado());
            return guardada;
        });
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.buscarConfirmadasPorCurso(curso.getId())).thenReturn(List.of());
        when(cursoRepositorioPort.guardar(any(Curso.class)))
                .thenThrow(new RuntimeException("Error de conexión al guardar curso"));

        ejecutarProcesamientoTareaUseCase.ejecutar(tarea.getId());

        verify(pendingTaskRepositorioPort, times(2)).guardar(tarea);
        assertEquals(List.of(EstadoTarea.PROCESSING, EstadoTarea.FAILED), estadosPersistidos);
        assertEquals(EstadoTarea.FAILED, tarea.getEstado());
        assertEquals("Error de conexión al guardar curso", tarea.getMensajeError());
        assertNull(tarea.getResultadoJson());
        assertNotNull(tarea.getFinalizadoEn());
    }

    @Test
    void debeMarcarTareaEnFailedCuandoFallaLaSerializacionDelResultado() {
        Curso curso = crearCursoEnCurso();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, curso.getId());

        when(pendingTaskRepositorioPort.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));
        when(pendingTaskRepositorioPort.guardar(any(PendingTask.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.buscarConfirmadasPorCurso(curso.getId())).thenReturn(List.of());
        when(cursoRepositorioPort.guardar(any(Curso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(serializadorResultadoPort.serializar(any(ResumenCierreActa.class)))
                .thenThrow(new IllegalStateException("Error al serializar JSON"));

        ejecutarProcesamientoTareaUseCase.ejecutar(tarea.getId());

        assertEquals(EstadoTarea.FAILED, tarea.getEstado());
        assertEquals("Error al serializar JSON", tarea.getMensajeError());
        assertNotNull(tarea.getFinalizadoEn());
    }

    @Test
    void debeLanzarTareaInvalidaExceptionCuandoTaskIdEsNulo() {
        assertThrows(
                TareaInvalidaException.class,
                () -> ejecutarProcesamientoTareaUseCase.ejecutar(null)
        );

        verifyNoInteractions(
                pendingTaskRepositorioPort,
                cursoRepositorioPort,
                inscripcionRepositorioPort,
                serializadorResultadoPort
        );
    }

    @Test
    void debeLanzarTareaNoEncontradaExceptionCuandoLaTareaNoExiste() {
        UUID taskIdInexistente = UUID.randomUUID();
        when(pendingTaskRepositorioPort.buscarPorId(taskIdInexistente)).thenReturn(Optional.empty());

        TareaNoEncontradaException excepcion = assertThrows(
                TareaNoEncontradaException.class,
                () -> ejecutarProcesamientoTareaUseCase.ejecutar(taskIdInexistente)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verify(pendingTaskRepositorioPort, never()).guardar(any());
        verifyNoInteractions(cursoRepositorioPort, inscripcionRepositorioPort, serializadorResultadoPort);
    }

    @Test
    void debeRechazarReejecucionDeTareaYaCompletedSinAlterarlaNiGuardar() {
        PendingTask tareaCompletada = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tareaCompletada.iniciarProcesamiento();
        tareaCompletada.completar("{\"alumnosRegulares\":5}");

        when(pendingTaskRepositorioPort.buscarPorId(tareaCompletada.getId()))
                .thenReturn(Optional.of(tareaCompletada));

        assertThrows(
                TransicionTareaInvalidaException.class,
                () -> ejecutarProcesamientoTareaUseCase.ejecutar(tareaCompletada.getId())
        );

        assertEquals(EstadoTarea.COMPLETED, tareaCompletada.getEstado());
        assertEquals("{\"alumnosRegulares\":5}", tareaCompletada.getResultadoJson());
        verify(pendingTaskRepositorioPort, never()).guardar(any());
        verifyNoInteractions(cursoRepositorioPort, inscripcionRepositorioPort, serializadorResultadoPort);
    }

    @Test
    void debeRechazarReejecucionDeTareaYaFailedSinAlterarlaNiGuardar() {
        PendingTask tareaFallida = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tareaFallida.iniciarProcesamiento();
        tareaFallida.fallar("Error original");

        when(pendingTaskRepositorioPort.buscarPorId(tareaFallida.getId()))
                .thenReturn(Optional.of(tareaFallida));

        assertThrows(
                TransicionTareaInvalidaException.class,
                () -> ejecutarProcesamientoTareaUseCase.ejecutar(tareaFallida.getId())
        );

        assertEquals(EstadoTarea.FAILED, tareaFallida.getEstado());
        assertEquals("Error original", tareaFallida.getMensajeError());
        verify(pendingTaskRepositorioPort, never()).guardar(any());
        verifyNoInteractions(cursoRepositorioPort, inscripcionRepositorioPort, serializadorResultadoPort);
    }
}
