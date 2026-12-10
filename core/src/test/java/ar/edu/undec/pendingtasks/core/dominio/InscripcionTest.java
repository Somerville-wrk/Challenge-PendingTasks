package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InscripcionTest {

    private static final BigDecimal ARANCEL_CURSO = new BigDecimal("15000.00");
    private static final String EMAIL_VALIDO = "estudiante@undec.edu.ar";
    private static final String NOMBRE_VALIDO = "Ana García";

    private Curso crearCursoArancelado() {
        return Curso.factory(
                "CUR-001",
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 3, 15),
                ARANCEL_CURSO,
                EstadoCurso.PUBLICADO
        );
    }

    private Curso crearCursoGratuito() {
        return Curso.factory(
                "CUR-002",
                "Taller de Git",
                40,
                LocalDate.of(2026, 4, 1),
                BigDecimal.ZERO,
                EstadoCurso.PUBLICADO
        );
    }

    @Test
    void debeCrearInscripcionConfirmadaCuandoAbonaElArancelCompletoYNormalizarCampos() {
        Curso curso = crearCursoArancelado();

        Inscripcion inscripcion = Inscripcion.factory(
                curso,
                "  Ana.Garcia@UNdeC.edu.ar  ",
                "  Ana García  ",
                ARANCEL_CURSO
        );

        assertNotNull(inscripcion.getId());
        assertEquals(curso, inscripcion.getCurso());
        assertEquals("ana.garcia@undec.edu.ar", inscripcion.getEstudianteEmail());
        assertEquals(NOMBRE_VALIDO, inscripcion.getEstudianteNombre());
        assertNotNull(inscripcion.getFechaInscripcion());
        assertEquals(EstadoInscripcion.CONFIRMADA, inscripcion.getEstado());
        assertEquals(ARANCEL_CURSO, inscripcion.getMontoAbonado());
    }

    @Test
    void debeCrearInscripcionPendientePagoCuandoAbonaMenosQueElArancel() {
        Curso curso = crearCursoArancelado();

        Inscripcion inscripcion = Inscripcion.factory(
                curso,
                EMAIL_VALIDO,
                NOMBRE_VALIDO,
                new BigDecimal("5000.00")
        );

        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, inscripcion.getEstado());
        assertEquals(new BigDecimal("5000.00"), inscripcion.getMontoAbonado());
    }

    @Test
    void debeCrearInscripcionConfirmadaCuandoElCursoEsGratuitoYElMontoEsCero() {
        Curso cursoGratuito = crearCursoGratuito();

        Inscripcion inscripcion = Inscripcion.factory(
                cursoGratuito,
                EMAIL_VALIDO,
                NOMBRE_VALIDO,
                BigDecimal.ZERO
        );

        assertEquals(EstadoInscripcion.CONFIRMADA, inscripcion.getEstado());
        assertEquals(BigDecimal.ZERO, inscripcion.getMontoAbonado());
    }

    @Test
    void debeRechazarCursoNulo() {
        InscripcionInvalidaException excepcion = assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(null, EMAIL_VALIDO, NOMBRE_VALIDO, ARANCEL_CURSO)
        );

        assertInstanceOf(DominioException.class, excepcion);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "correo-invalido", "sin-arroba.com", "@undec.edu.ar", "ana@undec", "ana @undec.edu.ar"})
    void debeRechazarEmailInvalido(String emailInvalido) {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(curso, emailInvalido, NOMBRE_VALIDO, ARANCEL_CURSO)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void debeRechazarNombreEstudianteNuloOVacio(String nombreInvalido) {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(curso, EMAIL_VALIDO, nombreInvalido, ARANCEL_CURSO)
        );
    }

    @Test
    void debeRechazarMontoAbonadoNulo() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(curso, EMAIL_VALIDO, NOMBRE_VALIDO, null)
        );
    }

    @Test
    void debeRechazarMontoAbonadoNegativo() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(curso, EMAIL_VALIDO, NOMBRE_VALIDO, new BigDecimal("-0.01"))
        );
    }

    @Test
    void debeRechazarMontoAbonadoSuperiorAlArancelDelCurso() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.factory(curso, EMAIL_VALIDO, NOMBRE_VALIDO, new BigDecimal("15000.01"))
        );
    }

    @Test
    void debeReconstituirInscripcionPreservandoIdFechaEstadoYAtributos() {
        Curso curso = crearCursoArancelado();
        UUID idExistente = UUID.randomUUID();
        LocalDateTime fechaExistente = LocalDateTime.of(2026, 2, 10, 14, 30);

        Inscripcion inscripcion = Inscripcion.reconstituir(
                idExistente,
                curso,
                EMAIL_VALIDO,
                NOMBRE_VALIDO,
                fechaExistente,
                EstadoInscripcion.CANCELADA,
                BigDecimal.ZERO
        );

        assertEquals(idExistente, inscripcion.getId());
        assertEquals(curso, inscripcion.getCurso());
        assertEquals(EMAIL_VALIDO, inscripcion.getEstudianteEmail());
        assertEquals(NOMBRE_VALIDO, inscripcion.getEstudianteNombre());
        assertEquals(fechaExistente, inscripcion.getFechaInscripcion());
        assertEquals(EstadoInscripcion.CANCELADA, inscripcion.getEstado());
        assertEquals(BigDecimal.ZERO, inscripcion.getMontoAbonado());
    }

    @Test
    void debeRechazarReconstitucionConIdNulo() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.reconstituir(
                        null,
                        curso,
                        EMAIL_VALIDO,
                        NOMBRE_VALIDO,
                        LocalDateTime.now(),
                        EstadoInscripcion.CONFIRMADA,
                        ARANCEL_CURSO
                )
        );
    }

    @Test
    void debeRechazarReconstitucionConFechaInscripcionNula() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.reconstituir(
                        UUID.randomUUID(),
                        curso,
                        EMAIL_VALIDO,
                        NOMBRE_VALIDO,
                        null,
                        EstadoInscripcion.CONFIRMADA,
                        ARANCEL_CURSO
                )
        );
    }

    @Test
    void debeRechazarReconstitucionConEstadoNulo() {
        Curso curso = crearCursoArancelado();

        assertThrows(
                InscripcionInvalidaException.class,
                () -> Inscripcion.reconstituir(
                        UUID.randomUUID(),
                        curso,
                        EMAIL_VALIDO,
                        NOMBRE_VALIDO,
                        LocalDateTime.now(),
                        null,
                        ARANCEL_CURSO
                )
        );
    }
}
