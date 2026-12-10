package ar.edu.undec.pendingtasks.adapter.web.controlador;

import ar.edu.undec.pendingtasks.adapter.web.excepcion.GlobalExceptionHandler;
import ar.edu.undec.pendingtasks.adapter.web.mapper.CursoServiceMapper;
import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoCommand;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.excepcion.CursoDuplicadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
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

@WebMvcTest(controllers = CrearCursoController.class)
@Import({CursoServiceMapper.class, GlobalExceptionHandler.class})
class CrearCursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearCursoInput crearCursoInput;

    @Test
    void debeCrearCursoYRetornar201ConHeaderLocationYJson() throws Exception {
        UUID cursoId = UUID.randomUUID();
        Curso cursoCreado = Curso.reconstituir(
                cursoId,
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                new BigDecimal("15000.00"),
                EstadoCurso.EN_CURSO
        );

        when(crearCursoInput.ejecutar(any(CrearCursoCommand.class))).thenReturn(cursoCreado);

        String payload = """
                {
                  "codigo": "CUR-001",
                  "titulo": "Programación Avanzada I",
                  "cupoMaximo": 30,
                  "fechaInicio": "2026-03-15",
                  "arancel": 15000.00,
                  "estado": "EN_CURSO"
                }
                """;

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/cursos/" + cursoId))
                .andExpect(jsonPath("$.id").value(cursoId.toString()))
                .andExpect(jsonPath("$.codigo").value("CUR-001"))
                .andExpect(jsonPath("$.titulo").value("Programación Avanzada I"))
                .andExpect(jsonPath("$.cupoMaximo").value(30))
                .andExpect(jsonPath("$.fechaInicio").value("2026-03-15"))
                .andExpect(jsonPath("$.estado").value("EN_CURSO"))
                .andExpect(jsonPath("$.arancel").value(15000.00));

        verify(crearCursoInput).ejecutar(new CrearCursoCommand(
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                new BigDecimal("15000.00"),
                EstadoCurso.EN_CURSO
        ));
    }

    @Test
    void debeRetornar400CuandoElPayloadEsInvalido() throws Exception {
        String payloadInvalido = """
                {
                  "codigo": "INVALIDO",
                  "titulo": "   ",
                  "cupoMaximo": 0,
                  "fechaInicio": "2026-03-15",
                  "arancel": -100
                }
                """;

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.ruta").value("/api/cursos"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(crearCursoInput);
    }

    @Test
    void debeRetornar400CuandoElDominioLanzaCursoInvalidoException() throws Exception {
        when(crearCursoInput.ejecutar(any(CrearCursoCommand.class)))
                .thenThrow(new CursoInvalidoException("El código del curso debe respetar el formato CUR-001"));

        String payload = """
                {
                  "codigo": "CUR-001",
                  "titulo": "Programación Avanzada I",
                  "cupoMaximo": 30,
                  "fechaInicio": "2026-03-15",
                  "arancel": 15000.00
                }
                """;

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje").value("El código del curso debe respetar el formato CUR-001"))
                .andExpect(jsonPath("$.ruta").value("/api/cursos"));
    }

    @Test
    void debeRetornar409CuandoElCursoEstaDuplicado() throws Exception {
        when(crearCursoInput.ejecutar(any(CrearCursoCommand.class)))
                .thenThrow(new CursoDuplicadoException("CUR-001"));

        String payload = """
                {
                  "codigo": "CUR-001",
                  "titulo": "Programación Avanzada I",
                  "cupoMaximo": 30,
                  "fechaInicio": "2026-03-15",
                  "arancel": 15000.00,
                  "estado": "PUBLICADO"
                }
                """;

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.mensaje", containsString("CUR-001")))
                .andExpect(jsonPath("$.ruta").value("/api/cursos"));
    }
}
