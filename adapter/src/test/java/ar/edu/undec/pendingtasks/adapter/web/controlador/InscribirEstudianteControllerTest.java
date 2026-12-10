package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.excepcion.GlobalExceptionHandler;
import ar.edu.undec.pendingtasks.adapter.web.mapper.InscripcionServiceMapper;
import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteCommand;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.excepcion.CupoAgotadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoInscribibleException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionDuplicadaException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InscribirEstudianteController.class)
@Import({InscripcionServiceMapper.class, GlobalExceptionHandler.class})
class InscribirEstudianteControllerTest {

    private static final String PAYLOAD_VALIDO = """
            {
              "estudianteEmail": "ana.garcia@undec.edu.ar",
              "estudianteNombre": "Ana García",
              "montoAbonado": 15000.00
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InscribirEstudianteInput inscribirEstudianteInput;

    @Test
    void debeInscribirEstudianteYRetornar201ConHeaderLocationYJson() throws Exception {
        UUID cursoId = UUID.randomUUID();
        UUID inscripcionId = UUID.randomUUID();
        LocalDateTime fechaInscripcion = LocalDateTime.of(2026, 3, 10, 12, 30, 0);

        Curso curso = Curso.reconstituir(
                cursoId,
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                new BigDecimal("15000.00"),
                EstadoCurso.PUBLICADO
        );
        Inscripcion inscripcion = Inscripcion.reconstituir(
                inscripcionId,
                curso,
                "ana.garcia@undec.edu.ar",
                "Ana García",
                fechaInscripcion,
                EstadoInscripcion.CONFIRMADA,
                new BigDecimal("15000.00")
        );

        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenReturn(inscripcion);

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/cursos/" + cursoId + "/inscripciones/" + inscripcionId
                ))
                .andExpect(jsonPath("$.id").value(inscripcionId.toString()))
                .andExpect(jsonPath("$.cursoId").value(cursoId.toString()))
                .andExpect(jsonPath("$.cursoCodigo").value("CUR-001"))
                .andExpect(jsonPath("$.estudianteEmail").value("ana.garcia@undec.edu.ar"))
                .andExpect(jsonPath("$.estudianteNombre").value("Ana García"))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.montoAbonado").value(15000.00));

        verify(inscribirEstudianteInput).ejecutar(new InscribirEstudianteCommand(
                cursoId,
                "ana.garcia@undec.edu.ar",
                "Ana García",
                new BigDecimal("15000.00")
        ));
    }

    @Test
    void debeRetornar400CuandoElPayloadNoCumpleValidaciones() throws Exception {
        UUID cursoId = UUID.randomUUID();
        String payloadInvalido = """
                {
                  "estudianteEmail": "correo-malo",
                  "estudianteNombre": "   ",
                  "montoAbonado": -10
                }
                """;

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));

        verifyNoInteractions(inscribirEstudianteInput);
    }

    @Test
    void debeRetornar400CuandoElCursoIdNoEsUnUuidValido() throws Exception {
        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", "no-es-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje", containsString("cursoId")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/no-es-uuid/inscripciones"));

        verifyNoInteractions(inscribirEstudianteInput);
    }

    @Test
    void debeRetornar400CuandoElDominioLanzaInscripcionInvalidaException() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenThrow(new InscripcionInvalidaException("El monto abonado no puede superar el arancel del curso"));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje").value("El monto abonado no puede superar el arancel del curso"))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));
    }

    @Test
    void debeRetornar404CuandoElCursoNoExiste() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenThrow(new CursoNoEncontradoException(cursoId));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.mensaje", containsString(cursoId.toString())))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));
    }

    @Test
    void debeRetornar409CuandoElCursoNoAdmiteInscripciones() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenThrow(new CursoNoInscribibleException(cursoId, EstadoCurso.FINALIZADO));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.mensaje", containsString("FINALIZADO")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));
    }

    @Test
    void debeRetornar409CuandoLaInscripcionEstaDuplicada() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenThrow(new InscripcionDuplicadaException(cursoId, "ana.garcia@undec.edu.ar"));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje", containsString("ana.garcia@undec.edu.ar")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));
    }

    @Test
    void debeRetornar409CuandoElCupoEstaAgotado() throws Exception {
        UUID cursoId = UUID.randomUUID();
        when(inscribirEstudianteInput.ejecutar(any(InscribirEstudianteCommand.class)))
                .thenThrow(new CupoAgotadoException(cursoId, 30));

        mockMvc.perform(post("/api/cursos/{cursoId}/inscripciones", cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensaje", containsString("30")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos/" + cursoId + "/inscripciones"));
    }
}
