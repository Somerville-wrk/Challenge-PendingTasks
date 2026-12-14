package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.ConsultarEstadoTareaInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarEstadoTareaUseCaseTest {

    @Mock
    private PendingTaskRepositorioPort pendingTaskRepositorioPort;

    private ConsultarEstadoTareaInput consultarEstadoTareaUseCase;

    @BeforeEach
    void setUp() {
        consultarEstadoTareaUseCase = new ConsultarEstadoTareaUseCase(pendingTaskRepositorioPort);
    }

    @ParameterizedTest
    @EnumSource(EstadoTarea.class)
    void debeRetornarLaTareaEnCualquierEstadoCuandoExiste(EstadoTarea estado) {
        UUID taskId = UUID.randomUUID();
        LocalDateTime creadoEn = LocalDateTime.of(2026, 4, 10, 10, 0);
        LocalDateTime finalizadoEn = (estado == EstadoTarea.COMPLETED || estado == EstadoTarea.FAILED)
                ? LocalDateTime.of(2026, 4, 10, 10, 1)
                : null;
        String resultadoJson = estado == EstadoTarea.COMPLETED ? "{\"alumnosRegulares\":10}" : null;
        String mensajeError = estado == EstadoTarea.FAILED ? "Fallo en worker" : null;

        PendingTask tareaExistente = PendingTask.reconstituir(
                taskId,
                TipoTarea.CIERRE_ACTA_CURSO,
                UUID.randomUUID(),
                estado,
                mensajeError,
                resultadoJson,
                creadoEn,
                finalizadoEn
        );

        when(pendingTaskRepositorioPort.buscarPorId(taskId)).thenReturn(Optional.of(tareaExistente));

        PendingTask resultado = consultarEstadoTareaUseCase.ejecutar(taskId);

        verify(pendingTaskRepositorioPort).buscarPorId(taskId);
        assertSame(tareaExistente, resultado);
        assertEquals(estado, resultado.getEstado());
        assertEquals(resultadoJson, resultado.getResultadoJson());
        assertEquals(mensajeError, resultado.getMensajeError());
    }

    @Test
    void debeLanzarTareaInvalidaExceptionSinConsultarRepositorioCuandoTaskIdEsNulo() {
        assertThrows(
                TareaInvalidaException.class,
                () -> consultarEstadoTareaUseCase.ejecutar(null)
        );

        verifyNoInteractions(pendingTaskRepositorioPort);
    }

    @Test
    void debeLanzarTareaNoEncontradaExceptionCuandoLaTareaNoExiste() {
        UUID taskIdInexistente = UUID.randomUUID();
        when(pendingTaskRepositorioPort.buscarPorId(taskIdInexistente)).thenReturn(Optional.empty());

        assertThrows(
                TareaNoEncontradaException.class,
                () -> consultarEstadoTareaUseCase.ejecutar(taskIdInexistente)
        );

        verify(pendingTaskRepositorioPort).buscarPorId(taskIdInexistente);
    }
}
