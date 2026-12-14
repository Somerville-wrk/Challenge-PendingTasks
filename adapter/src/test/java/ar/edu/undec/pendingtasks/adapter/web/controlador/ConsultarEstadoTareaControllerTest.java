package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.excepcion.GlobalExceptionHandler;
import ar.edu.undec.pendingtasks.adapter.web.mapper.TaskServiceMapper;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.ConsultarEstadoTareaInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ConsultarEstadoTareaController.class)
@Import({TaskServiceMapper.class, GlobalExceptionHandler.class})
class ConsultarEstadoTareaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultarEstadoTareaInput consultarEstadoTareaInput;

    @Test
    void debeRetornar200ConTareaEnEstadoPending() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID cursoId = UUID.randomUUID();
        PendingTask tarea = PendingTask.reconstituir(
                taskId,
                TipoTarea.CIERRE_ACTA_CURSO,
                cursoId,
                EstadoTarea.PENDING,
                null,
                null,
                LocalDateTime.of(2026, 4, 15, 10, 0),
                null
        );

        when(consultarEstadoTareaInput.ejecutar(taskId)).thenReturn(tarea);

        mockMvc.perform(get("/api/tasks/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId.toString()))
                .andExpect(jsonPath("$.tipo").value("CIERRE_ACTA_CURSO"))
                .andExpect(jsonPath("$.referenciaId").value(cursoId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.resultadoJson").value(nullValue()))
                .andExpect(jsonPath("$.mensajeError").value(nullValue()))
                .andExpect(jsonPath("$.creadoEn").isNotEmpty())
                .andExpect(jsonPath("$.finalizadoEn").value(nullValue()));
    }

    @Test
    void debeRetornar200ConTareaCompletedYResultadoJson() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID cursoId = UUID.randomUUID();
        String resultadoJson = "{\"cursoCodigo\":\"CUR-001\",\"alumnosRegulares\":2,\"totalRecaudado\":30000.00}";
        PendingTask tarea = PendingTask.reconstituir(
                taskId,
                TipoTarea.CIERRE_ACTA_CURSO,
                cursoId,
                EstadoTarea.COMPLETED,
                null,
                resultadoJson,
                LocalDateTime.of(2026, 4, 15, 10, 0),
                LocalDateTime.of(2026, 4, 15, 10, 1)
        );

        when(consultarEstadoTareaInput.ejecutar(taskId)).thenReturn(tarea);

        mockMvc.perform(get("/api/tasks/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId.toString()))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.resultadoJson").value(resultadoJson))
                .andExpect(jsonPath("$.mensajeError").value(nullValue()))
                .andExpect(jsonPath("$.finalizadoEn").isNotEmpty());
    }

    @Test
    void debeRetornar200ConTareaFailedYMensajeError() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID cursoId = UUID.randomUUID();
        PendingTask tarea = PendingTask.reconstituir(
                taskId,
                TipoTarea.CIERRE_ACTA_CURSO,
                cursoId,
                EstadoTarea.FAILED,
                "Fallo en el cierre contable",
                null,
                LocalDateTime.of(2026, 4, 15, 10, 0),
                LocalDateTime.of(2026, 4, 15, 10, 1)
        );

        when(consultarEstadoTareaInput.ejecutar(taskId)).thenReturn(tarea);

        mockMvc.perform(get("/api/tasks/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.mensajeError").value("Fallo en el cierre contable"))
                .andExpect(jsonPath("$.resultadoJson").value(nullValue()))
                .andExpect(jsonPath("$.finalizadoEn").isNotEmpty());
    }

    @Test
    void debeRetornar400CuandoTaskIdNoEsUuidValido() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", "id-invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje", containsString("taskId")))
                .andExpect(jsonPath("$.ruta").value("/api/tasks/id-invalido"));

        verifyNoInteractions(consultarEstadoTareaInput);
    }

    @Test
    void debeRetornar404CuandoLaTareaNoExiste() throws Exception {
        UUID taskId = UUID.randomUUID();
        when(consultarEstadoTareaInput.ejecutar(taskId))
                .thenThrow(new TareaNoEncontradaException(taskId));

        mockMvc.perform(get("/api/tasks/{taskId}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje", containsString(taskId.toString())));
    }
}
