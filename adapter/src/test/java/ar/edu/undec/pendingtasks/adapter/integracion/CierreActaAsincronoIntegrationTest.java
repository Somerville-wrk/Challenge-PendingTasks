package ar.edu.undec.pendingtasks.adapter.integracion;

import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.CursoJpaRepository;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.InscripcionJpaRepository;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.PendingTaskJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CierreActaAsincronoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CursoRepositorioPort cursoRepositorioPort;

    @Autowired
    private PendingTaskJpaRepository pendingTaskJpaRepository;

    @Autowired
    private InscripcionJpaRepository inscripcionJpaRepository;

    @Autowired
    private CursoJpaRepository cursoJpaRepository;

    @AfterEach
    void limpiarBaseDeDatos() {
        pendingTaskJpaRepository.deleteAll();
        inscripcionJpaRepository.deleteAll();
        cursoJpaRepository.deleteAll();
    }

    @Test
    void debeEjecutarFlujoAsincronoCompletoDeCierreDeActaYFinalizarCursoEnH2() throws Exception {
        String crearCursoPayload = """
                {
                  "codigo": "CUR-900",
                  "titulo": "Programación Avanzada I",
                  "cupoMaximo": 30,
                  "fechaInicio": "2026-03-15",
                  "arancel": 15000.00,
                  "estado": "EN_CURSO"
                }
                """;

        MvcResult cursoResult = mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearCursoPayload))
                .andExpect(status().isCreated())
                .andReturn();

        UUID cursoId = UUID.fromString(
                objectMapper.readTree(cursoResult.getResponse().getContentAsString()).get("id").asText()
        );

        String inscripcionConfirmada1 = """
                {
                  "estudianteEmail": "ana@undec.edu.ar",
                  "estudianteNombre": "Ana García",
                  "montoAbonado": 15000.00
                }
                """;
        String inscripcionConfirmada2 = """
                {
                  "estudianteEmail": "luis@undec.edu.ar",
                  "estudianteNombre": "Luis Gómez",
                  "montoAbonado": 15000.00
                }
                """;
        String inscripcionPendiente = """
                {
                  "estudianteEmail": "marta@undec.edu.ar",
                  "estudianteNombre": "Marta López",
                  "montoAbonado": 5000.00
                }
                """;

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcionConfirmada1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcionConfirmada2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscripcionPendiente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE_PAGO"));

        MvcResult cierreResult = mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isAccepted())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.taskId").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        String taskId = objectMapper.readTree(cierreResult.getResponse().getContentAsString())
                .get("taskId")
                .asText();
        String locationHeader = cierreResult.getResponse().getHeader("Location");
        assertEquals("/api/tasks/" + taskId, locationHeader);

        AtomicReference<JsonNode> respuestaFinal = new AtomicReference<>();

        await()
                .atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(50))
                .untilAsserted(() -> {
                    MvcResult pollingResult = mockMvc.perform(get("/api/tasks/{taskId}", taskId))
                            .andExpect(status().isOk())
                            .andReturn();
                    JsonNode body = objectMapper.readTree(pollingResult.getResponse().getContentAsString());
                    assertEquals("COMPLETED", body.get("status").asText());
                    respuestaFinal.set(body);
                });

        JsonNode tareaCompletada = respuestaFinal.get();
        assertNotNull(tareaCompletada);
        assertTrue(tareaCompletada.get("mensajeError").isNull());
        assertNotNull(tareaCompletada.get("finalizadoEn").asText());

        JsonNode resumen = objectMapper.readTree(tareaCompletada.get("resultadoJson").asText());
        assertEquals(cursoId.toString(), resumen.get("cursoId").asText());
        assertEquals("CUR-900", resumen.get("cursoCodigo").asText());
        assertEquals(2L, resumen.get("alumnosRegulares").asLong());
        assertEquals(0, new BigDecimal("30000.00").compareTo(resumen.get("totalRecaudado").decimalValue()));

        Curso cursoActualizado = cursoRepositorioPort.buscarPorId(cursoId).orElseThrow();
        assertEquals(EstadoCurso.FINALIZADO, cursoActualizado.getEstado());

        mockMvc.perform(post("/api/cursos/{cursoId}/cierre-acta", cursoId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
