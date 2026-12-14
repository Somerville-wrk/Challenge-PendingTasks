package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.excepcion.GlobalExceptionHandler;
import ar.edu.undec.pendingtasks.adapter.web.mapper.TaskServiceMapper;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.excepcion.CierreActaYaEnProcesoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoCerrableException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoYaFinalizadoException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.SolicitarCierreActaCursoInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SolicitarCierreActaCursoController.class)
@Import({TaskServiceMapper.class, GlobalExceptionHandler.class})
class SolicitarCierreActaCursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitarCierreActaCursoInput solicitarCierreActaCursoInput;

    @Test
    void debeEncolarCierreActaYRetornar202ConHeaderLocationYTicketPending() throws Exception {
        UUID cursoId = UUID.randomUUID();
        PendingTask tarea = PendingTask.factory(TipoTarea.CIERRE_ACTA_CURSO, cursoId);

        when(solicitarCierreActaCursoInput.ejecutar(cursoId)).thenReturn(tarea);

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isAccepted())
                .andExpect(header().string("Location", "/api/tasks/" + tarea.getId()))
                .andExpect(jsonPath("$.taskId").value(tarea.getId().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(solicitarCierreActaCursoInput).ejecutar(cursoId);
    }

    @Test
    void debeRetornar400CuandoElCursoIdNoEsUuidValido() throws Exception {
        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", "uuid-invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje", containsString("cursoId")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/uuid-invalido/cierre-acta"));

        verifyNoInteractions(solicitarCierreActaCursoInput);
    }

    @Test
    void debeRetornar400CuandoElDominioLanzaTareaInvalidaException() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(solicitarCierreActaCursoInput.ejecutar(cursoId))
                .thenThrow(new TareaInvalidaException("Datos inválidos para la tarea"));

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje").value("Datos inválidos para la tarea"));
    }

    @Test
    void debeRetornar404CuandoElCursoNoExiste() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(solicitarCierreActaCursoInput.ejecutar(cursoId))
                .thenThrow(new CursoNoEncontradoException(cursoId));

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje", containsString(cursoId.toString())));
    }

    @Test
    void debeRetornar409CuandoElCursoYaEstaFinalizado() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(solicitarCierreActaCursoInput.ejecutar(cursoId))
                .thenThrow(new CursoYaFinalizadoException(cursoId));

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.mensaje", containsString("finalizado")));
    }

    @Test
    void debeRetornar409CuandoElCursoNoEsCerrable() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(solicitarCierreActaCursoInput.ejecutar(cursoId))
                .thenThrow(new CursoNoCerrableException(cursoId, EstadoCurso.BORRADOR));

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje", containsString("BORRADOR")));
    }

    @Test
    void debeRetornar409CuandoYaExisteUnCierreDeActaEnProceso() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(solicitarCierreActaCursoInput.ejecutar(cursoId))
                .thenThrow(new CierreActaYaEnProcesoException(cursoId));

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje", containsString(cursoId.toString())));
    }
}
