package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TransicionTareaInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PendingTaskTest {

    @Test
    void debeCrearTareaEnEstadoPendingConIdYFechaDeCreacion() {
        UUID referenciaId = UUID.randomUUID();

        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, referenciaId);

        assertNotNull(tarea.getId());
        assertEquals(TipoTarea.CIERRE_ACTA_CURSO, tarea.getTipo());
        assertEquals(referenciaId, tarea.getReferenciaId());
        assertEquals(EstadoTarea.PENDING, tarea.getEstado());
        assertNull(tarea.getMensajeError());
        assertNull(tarea.getResultadoJson());
        assertNotNull(tarea.getCreadoEn());
        assertNull(tarea.getFinalizadoEn());
    }

    @Test
    void debeRechazarCreacionCuandoTipoEsNulo() {
        TareaInvalidaException excepcion = assertThrows(
                TareaInvalidaException.class,
                () -> PendingTask.factory(null, UUID.randomUUID())
        );

        assertInstanceOf(DominioException.class, excepcion);
    }

    @Test
    void debeRechazarCreacionCuandoReferenciaIdEsNula() {
        assertThrows(
                TareaInvalidaException.class,
                () -> PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, null)
        );
    }

    @Test
    void debeReconstituirTareaPreservandoTodosSusAtributos() {
        UUID id = UUID.randomUUID();
        UUID referenciaId = UUID.randomUUID();
        LocalDateTime creadoEn = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime finalizadoEn = LocalDateTime.of(2026, 4, 1, 10, 2);
        String resultadoJson = "{\"alumnosRegulares\":10}";

        PendingTask tarea = PendingTask.reconstituir(
                id,
                TipoTarea.AUDITORIA_INSCRIPCIONES,
                referenciaId,
                EstadoTarea.COMPLETED,
                null,
                resultadoJson,
                creadoEn,
                finalizadoEn
        );

        assertEquals(id, tarea.getId());
        assertEquals(TipoTarea.AUDITORIA_INSCRIPCIONES, tarea.getTipo());
        assertEquals(referenciaId, tarea.getReferenciaId());
        assertEquals(EstadoTarea.COMPLETED, tarea.getEstado());
        assertNull(tarea.getMensajeError());
        assertEquals(resultadoJson, tarea.getResultadoJson());
        assertEquals(creadoEn, tarea.getCreadoEn());
        assertEquals(finalizadoEn, tarea.getFinalizadoEn());
    }

    @Test
    void debeRechazarReconstitucionConCamposObligatoriosNulos() {
        UUID id = UUID.randomUUID();
        UUID referenciaId = UUID.randomUUID();
        LocalDateTime creadoEn = LocalDateTime.now();

        assertThrows(TareaInvalidaException.class, () -> PendingTask.reconstituir(
                null, TipoTarea.CIERRE_ACTA_CURSO, referenciaId, EstadoTarea.PENDING, null, null, creadoEn, null));
        assertThrows(TareaInvalidaException.class, () -> PendingTask.reconstituir(
                id, null, referenciaId, EstadoTarea.PENDING, null, null, creadoEn, null));
        assertThrows(TareaInvalidaException.class, () -> PendingTask.reconstituir(
                id, TipoTarea.CIERRE_ACTA_CURSO, null, EstadoTarea.PENDING, null, null, creadoEn, null));
        assertThrows(TareaInvalidaException.class, () -> PendingTask.reconstituir(
                id, TipoTarea.CIERRE_ACTA_CURSO, referenciaId, null, null, null, creadoEn, null));
        assertThrows(TareaInvalidaException.class, () -> PendingTask.reconstituir(
                id, TipoTarea.CIERRE_ACTA_CURSO, referenciaId, EstadoTarea.PENDING, null, null, null, null));
    }

    @Test
    void debeTransicionarCorrectamenteDePendingAProcessingYACompleted() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());

        tarea.iniciarProcesamiento();
        assertEquals(EstadoTarea.PROCESSING, tarea.getEstado());
        assertNull(tarea.getFinalizadoEn());

        String resumen = "{\"totalRecaudado\":45000.00,\"alumnosRegulares\":3}";
        tarea.completar(resumen);

        assertEquals(EstadoTarea.COMPLETED, tarea.getEstado());
        assertEquals(resumen, tarea.getResultadoJson());
        assertNull(tarea.getMensajeError());
        assertNotNull(tarea.getFinalizadoEn());
    }

    @Test
    void debeTransicionarCorrectamenteDeProcessingAFailedRegistrandoMensajeError() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();

        tarea.fallar("  Error al consolidar inscripciones  ");

        assertEquals(EstadoTarea.FAILED, tarea.getEstado());
        assertEquals("Error al consolidar inscripciones", tarea.getMensajeError());
        assertNull(tarea.getResultadoJson());
        assertNotNull(tarea.getFinalizadoEn());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void debeAsignarMensajeErrorPorDefectoCuandoFallarRecibeMensajeNuloOVacio(String mensajeVacio) {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();

        tarea.fallar(mensajeVacio);

        assertEquals(EstadoTarea.FAILED, tarea.getEstado());
        assertEquals("Error inesperado durante el procesamiento de la tarea", tarea.getMensajeError());
        assertNotNull(tarea.getFinalizadoEn());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void debeRechazarCompletarConResultadoJsonNuloOVacio(String resultadoInvalido) {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();

        assertThrows(TareaInvalidaException.class, () -> tarea.completar(resultadoInvalido));
        assertEquals(EstadoTarea.PROCESSING, tarea.getEstado());
    }

    @Test
    void debeRechazarCompletarOFallarDirectamenteDesdePending() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());

        TransicionTareaInvalidaException exCompletar = assertThrows(
                TransicionTareaInvalidaException.class,
                () -> tarea.completar("{\"ok\":true}")
        );
        assertInstanceOf(DominioException.class, exCompletar);

        assertThrows(TransicionTareaInvalidaException.class, () -> tarea.fallar("Error"));
        assertEquals(EstadoTarea.PENDING, tarea.getEstado());
    }

    @Test
    void debeRechazarIniciarProcesamientoCuandoYaEstaEnProcessing() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();

        assertThrows(TransicionTareaInvalidaException.class, tarea::iniciarProcesamiento);
    }

    @Test
    void debeRechazarCualquierTransicionDesdeEstadoTerminalCompleted() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();
        tarea.completar("{\"ok\":true}");

        assertThrows(TransicionTareaInvalidaException.class, tarea::iniciarProcesamiento);
        assertThrows(TransicionTareaInvalidaException.class, () -> tarea.completar("{\"otro\":true}"));
        assertThrows(TransicionTareaInvalidaException.class, () -> tarea.fallar("Fallo tardío"));
        assertEquals(EstadoTarea.COMPLETED, tarea.getEstado());
    }

    @Test
    void debeRechazarCualquierTransicionDesdeEstadoTerminalFailed() {
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, UUID.randomUUID());
        tarea.iniciarProcesamiento();
        tarea.fallar("Fallo original");

        assertThrows(TransicionTareaInvalidaException.class, tarea::iniciarProcesamiento);
        assertThrows(TransicionTareaInvalidaException.class, () -> tarea.completar("{\"ok\":true}"));
        assertThrows(TransicionTareaInvalidaException.class, () -> tarea.fallar("Segundo fallo"));
        assertEquals(EstadoTarea.FAILED, tarea.getEstado());
        assertEquals("Fallo original", tarea.getMensajeError());
    }
}
