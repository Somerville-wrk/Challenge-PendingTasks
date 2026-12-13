package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.CierreActaYaEnProcesoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoCerrableException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoYaFinalizadoException;
import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.SolicitarCierreActaCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.TaskDispatcherPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitarCierreActaCursoUseCaseTest {

    @Mock
    private CursoRepositorioPort cursoRepositorioPort;

    @Mock
    private PendingTaskRepositorioPort pendingTaskRepositorioPort;

    @Mock
    private TaskDispatcherPort taskDispatcherPort;

    private SolicitarCierreActaCursoInput solicitarCierreActaCursoUseCase;

    @BeforeEach
    void setUp() {
        solicitarCierreActaCursoUseCase = new SolicitarCierreActaCursoUseCase(
                cursoRepositorioPort,
                pendingTaskRepositorioPort,
                taskDispatcherPort
        );
    }

    private Curso crearCursoEnEstado(EstadoCurso estado) {
        return Curso.factory(
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                new BigDecimal("15000.00"),
                estado
        );
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"PUBLICADO", "EN_CURSO"})
    void debeEncolarTareaPendingYDespacharDespuesDeGuardarCuandoElCursoEstaHabilitado(EstadoCurso estadoHabilitado) {
        Curso curso = crearCursoEnEstado(estadoHabilitado);

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(pendingTaskRepositorioPort.existeActivaPorReferenciaYTipo(curso.getId(), TipoTarea.CIERRE_ACTA_CURSO))
                .thenReturn(false);
        when(pendingTaskRepositorioPort.guardar(any(PendingTask.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        PendingTask tareaCreada = solicitarCierreActaCursoUseCase.ejecutar(curso.getId());

        ArgumentCaptor<PendingTask> captor = ArgumentCaptor.forClass(PendingTask.class);
        InOrder orden = inOrder(pendingTaskRepositorioPort, taskDispatcherPort);
        orden.verify(pendingTaskRepositorioPort).guardar(captor.capture());
        orden.verify(taskDispatcherPort).despachar(tareaCreada.getId());

        PendingTask tareaPersistida = captor.getValue();
        assertNotNull(tareaCreada.getId());
        assertEquals(tareaPersistida.getId(), tareaCreada.getId());
        assertEquals(TipoTarea.CIERRE_ACTA_CURSO, tareaCreada.getTipo());
        assertEquals(curso.getId(), tareaCreada.getReferenciaId());
        assertEquals(EstadoTarea.PENDING, tareaCreada.getEstado());
    }

    @Test
    void debeLanzarTareaInvalidaExceptionSinConsultarPuertosCuandoCursoIdEsNulo() {
        assertThrows(
                TareaInvalidaException.class,
                () -> solicitarCierreActaCursoUseCase.ejecutar(null)
        );

        verifyNoInteractions(cursoRepositorioPort, pendingTaskRepositorioPort, taskDispatcherPort);
    }

    @Test
    void debeLanzarCursoNoEncontradoExceptionCuandoElCursoNoExiste() {
        UUID cursoIdInexistente = UUID.randomUUID();
        when(cursoRepositorioPort.buscarPorId(cursoIdInexistente)).thenReturn(Optional.empty());

        assertThrows(
                CursoNoEncontradoException.class,
                () -> solicitarCierreActaCursoUseCase.ejecutar(cursoIdInexistente)
        );

        verifyNoInteractions(pendingTaskRepositorioPort, taskDispatcherPort);
    }

    @Test
    void debeLanzarCursoYaFinalizadoExceptionCuandoElCursoYaEstaFinalizado() {
        Curso cursoFinalizado = crearCursoEnEstado(EstadoCurso.FINALIZADO);
        when(cursoRepositorioPort.buscarPorId(cursoFinalizado.getId())).thenReturn(Optional.of(cursoFinalizado));

        assertThrows(
                CursoYaFinalizadoException.class,
                () -> solicitarCierreActaCursoUseCase.ejecutar(cursoFinalizado.getId())
        );

        verifyNoInteractions(pendingTaskRepositorioPort, taskDispatcherPort);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"BORRADOR", "CANCELADO"})
    void debeLanzarCursoNoCerrableExceptionCuandoElCursoEstaEnBorradorOCancelado(EstadoCurso estadoNoCerrable) {
        Curso curso = crearCursoEnEstado(estadoNoCerrable);
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));

        assertThrows(
                CursoNoCerrableException.class,
                () -> solicitarCierreActaCursoUseCase.ejecutar(curso.getId())
        );

        verifyNoInteractions(pendingTaskRepositorioPort, taskDispatcherPort);
    }

    @Test
    void debeLanzarCierreActaYaEnProcesoExceptionSinGuardarNiDespacharCuandoYaExisteTareaActiva() {
        Curso curso = crearCursoEnEstado(EstadoCurso.EN_CURSO);
        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(pendingTaskRepositorioPort.existeActivaPorReferenciaYTipo(curso.getId(), TipoTarea.CIERRE_ACTA_CURSO))
                .thenReturn(true);

        CierreActaYaEnProcesoException excepcion = assertThrows(
                CierreActaYaEnProcesoException.class,
                () -> solicitarCierreActaCursoUseCase.ejecutar(curso.getId())
        );

        assertInstanceOf(DominioException.class, excepcion);
        verify(pendingTaskRepositorioPort).existeActivaPorReferenciaYTipo(curso.getId(), TipoTarea.CIERRE_ACTA_CURSO);
        verify(pendingTaskRepositorioPort, never()).guardar(any());
        verifyNoInteractions(taskDispatcherPort);
    }
}
