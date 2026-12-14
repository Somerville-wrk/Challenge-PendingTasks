package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.PendingTaskDataMapper;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PendingTaskDataMapper.class, PendingTaskRepositorioAdapter.class})
@ActiveProfiles("test")
class PendingTaskRepositorioAdapterTest {

    @Autowired
    private PendingTaskRepositorioAdapter pendingTaskRepositorioAdapter;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void debeGuardarYActualizarCicloDeVidaCompletoHastaCompletedConResultadoJsonExtenso() {
        UUID cursoId = UUID.randomUUID();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, cursoId);

        pendingTaskRepositorioAdapter.guardar(tarea);
        entityManager.clear();

        PendingTask recuperadaPending = pendingTaskRepositorioAdapter.buscarPorId(tarea.getId()).orElseThrow();
        assertEquals(EstadoTarea.PENDING, recuperadaPending.getEstado());
        assertEquals(cursoId, recuperadaPending.getReferenciaId());
        assertNull(recuperadaPending.getFinalizadoEn());

        recuperadaPending.iniciarProcesamiento();
        pendingTaskRepositorioAdapter.guardar(recuperadaPending);
        entityManager.clear();

        PendingTask recuperadaProcessing = pendingTaskRepositorioAdapter.buscarPorId(tarea.getId()).orElseThrow();
        assertEquals(EstadoTarea.PROCESSING, recuperadaProcessing.getEstado());

        String resultadoExtenso = "{\"cursoId\":\"" + cursoId + "\",\"detalle\":\"" + "x".repeat(400) + "\"}";
        recuperadaProcessing.completar(resultadoExtenso);
        pendingTaskRepositorioAdapter.guardar(recuperadaProcessing);
        entityManager.clear();

        PendingTask recuperadaCompleted = pendingTaskRepositorioAdapter.buscarPorId(tarea.getId()).orElseThrow();
        assertEquals(EstadoTarea.COMPLETED, recuperadaCompleted.getEstado());
        assertEquals(resultadoExtenso, recuperadaCompleted.getResultadoJson());
        assertNull(recuperadaCompleted.getMensajeError());
        assertNotNull(recuperadaCompleted.getFinalizadoEn());
    }

    @Test
    void debePersistirEstadoFailedConMensajeErrorYFechaDeFinalizacion() {
        UUID cursoId = UUID.randomUUID();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, cursoId);
        pendingTaskRepositorioAdapter.guardar(tarea);

        tarea.iniciarProcesamiento();
        tarea.fallar("Fallo de consistencia contable");
        pendingTaskRepositorioAdapter.guardar(tarea);
        entityManager.clear();

        PendingTask recuperada = pendingTaskRepositorioAdapter.buscarPorId(tarea.getId()).orElseThrow();
        assertEquals(EstadoTarea.FAILED, recuperada.getEstado());
        assertEquals("Fallo de consistencia contable", recuperada.getMensajeError());
        assertNull(recuperada.getResultadoJson());
        assertNotNull(recuperada.getFinalizadoEn());
    }

    @Test
    void debeRetornarVacioCuandoLaTareaNoExistePorId() {
        Optional<PendingTask> resultado = pendingTaskRepositorioAdapter.buscarPorId(UUID.randomUUID());

        assertTrue(resultado.isEmpty());
    }

    @Test
    void debeDetectarTareaActivaSoloParaEstadosPendingYProcessing() {
        UUID cursoId = UUID.randomUUID();

        assertFalse(pendingTaskRepositorioAdapter.existeActivaPorReferenciaYTipo(
                cursoId, TipoTarea.CIERRE_ACTA_CURSO));

        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, cursoId);
        pendingTaskRepositorioAdapter.guardar(tarea);
        assertTrue(pendingTaskRepositorioAdapter.existeActivaPorReferenciaYTipo(
                cursoId, TipoTarea.CIERRE_ACTA_CURSO));

        tarea.iniciarProcesamiento();
        pendingTaskRepositorioAdapter.guardar(tarea);
        assertTrue(pendingTaskRepositorioAdapter.existeActivaPorReferenciaYTipo(
                cursoId, TipoTarea.CIERRE_ACTA_CURSO));

        tarea.completar("{\"alumnosRegulares\":5}");
        pendingTaskRepositorioAdapter.guardar(tarea);
        assertFalse(pendingTaskRepositorioAdapter.existeActivaPorReferenciaYTipo(
                cursoId, TipoTarea.CIERRE_ACTA_CURSO));

        PendingTask tareaFallida = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, cursoId);
        pendingTaskRepositorioAdapter.guardar(tareaFallida);
        tareaFallida.iniciarProcesamiento();
        tareaFallida.fallar("Error temporal");
        pendingTaskRepositorioAdapter.guardar(tareaFallida);
        assertFalse(pendingTaskRepositorioAdapter.existeActivaPorReferenciaYTipo(
                cursoId, TipoTarea.CIERRE_ACTA_CURSO));
    }
}
