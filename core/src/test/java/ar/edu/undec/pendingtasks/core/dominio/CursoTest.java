package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoCerrableException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoYaFinalizadoException;
import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CursoTest {

    private static final String CODIGO_VALIDO = "CUR-001";
    private static final String TITULO_VALIDO = "Programación Avanzada I";
    private static final Integer CUPO_VALIDO = 30;
    private static final LocalDate FECHA_INICIO_VALIDA = LocalDate.of(2026, 3, 15);
    private static final BigDecimal ARANCEL_VALIDO = new BigDecimal("15000.00");

    @Test
    void debeCrearCursoValidoConEstadoExplicito() {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                "  Programación Avanzada I  ",
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.EN_CURSO
        );

        assertNotNull(curso.getId());
        assertEquals(CODIGO_VALIDO, curso.getCodigo());
        assertEquals(TITULO_VALIDO, curso.getTitulo());
        assertEquals(CUPO_VALIDO, curso.getCupoMaximo());
        assertEquals(FECHA_INICIO_VALIDA, curso.getFechaInicio());
        assertEquals(ARANCEL_VALIDO, curso.getArancel());
        assertEquals(EstadoCurso.EN_CURSO, curso.getEstado());
    }

    @Test
    void debeAsignarEstadoPublicadoPorDefectoCuandoEstadoEsNulo() {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                null
        );

        assertEquals(EstadoCurso.PUBLICADO, curso.getEstado());
    }

    @Test
    void debePermitirCrearCursoGratuitoConArancelCero() {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                BigDecimal.ZERO,
                EstadoCurso.PUBLICADO
        );

        assertEquals(BigDecimal.ZERO, curso.getArancel());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "CUR-01", "CUR-1000", "CUR001", "ABC-001", "cur-001", "CUR-00A"})
    void debeRechazarCodigoConFormatoInvalido(String codigoInvalido) {
        CursoInvalidoException excepcion = assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        codigoInvalido,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );

        assertInstanceOf(DominioException.class, excepcion);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void debeRechazarTituloNuloOVacio(String tituloInvalido) {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        tituloInvalido,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -50})
    void debeRechazarCupoMaximoMenorOIgualACero(int cupoInvalido) {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        cupoInvalido,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeRechazarCupoMaximoNulo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        null,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeRechazarFechaInicioNula() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        null,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeRechazarArancelNulo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        null,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeRechazarArancelNegativo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.factory(
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        new BigDecimal("-0.01"),
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeReconstituirCursoPreservandoSuIdentificadorYAtributos() {
        UUID idExistente = UUID.randomUUID();

        Curso curso = Curso.reconstituir(
                idExistente,
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.FINALIZADO
        );

        assertEquals(idExistente, curso.getId());
        assertEquals(CODIGO_VALIDO, curso.getCodigo());
        assertEquals(TITULO_VALIDO, curso.getTitulo());
        assertEquals(CUPO_VALIDO, curso.getCupoMaximo());
        assertEquals(FECHA_INICIO_VALIDA, curso.getFechaInicio());
        assertEquals(ARANCEL_VALIDO, curso.getArancel());
        assertEquals(EstadoCurso.FINALIZADO, curso.getEstado());
    }

    @Test
    void debeRechazarReconstitucionConIdNulo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.reconstituir(
                        null,
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        EstadoCurso.PUBLICADO
                )
        );
    }

    @Test
    void debeRechazarReconstitucionConEstadoNulo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> Curso.reconstituir(
                        UUID.randomUUID(),
                        CODIGO_VALIDO,
                        TITULO_VALIDO,
                        CUPO_VALIDO,
                        FECHA_INICIO_VALIDA,
                        ARANCEL_VALIDO,
                        null
                )
        );
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"PUBLICADO", "EN_CURSO"})
    void debeAdmitirInscripcionesCuandoElCursoEstaPublicadoOEnCurso(EstadoCurso estadoHabilitado) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoHabilitado
        );

        assertTrue(curso.admiteInscripciones());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"BORRADOR", "FINALIZADO", "CANCELADO"})
    void noDebeAdmitirInscripcionesCuandoElCursoEstaEnBorradorFinalizadoOCancelado(EstadoCurso estadoNoHabilitado) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoNoHabilitado
        );

        assertFalse(curso.admiteInscripciones());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"PUBLICADO", "EN_CURSO"})
    void debePermitirValidarCierreActaCuandoElCursoEstaPublicadoOEnCurso(EstadoCurso estadoHabilitado) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoHabilitado
        );

        assertDoesNotThrow(curso::validarParaCierreActa);
    }

    @Test
    void debeRechazarValidacionDeCierreActaConCursoYaFinalizadoExceptionCuandoYaEstaFinalizado() {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.FINALIZADO
        );

        CursoYaFinalizadoException excepcion = assertThrows(
                CursoYaFinalizadoException.class,
                curso::validarParaCierreActa
        );

        assertInstanceOf(DominioException.class, excepcion);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"BORRADOR", "CANCELADO"})
    void debeRechazarValidacionDeCierreActaConCursoNoCerrableExceptionEnBorradorOCancelado(EstadoCurso estadoInvalido) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoInvalido
        );

        CursoNoCerrableException excepcion = assertThrows(
                CursoNoCerrableException.class,
                curso::validarParaCierreActa
        );

        assertInstanceOf(DominioException.class, excepcion);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"PUBLICADO", "EN_CURSO"})
    void debeFinalizarCursoCuandoEstaPublicadoOEnCurso(EstadoCurso estadoInicial) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoInicial
        );

        curso.finalizar();

        assertEquals(EstadoCurso.FINALIZADO, curso.getEstado());
    }

    @Test
    void debeRechazarFinalizarCuandoElCursoYaEstaFinalizado() {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.FINALIZADO
        );

        assertThrows(CursoYaFinalizadoException.class, curso::finalizar);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCurso.class, names = {"BORRADOR", "CANCELADO"})
    void debeRechazarFinalizarCuandoElCursoEstaEnBorradorOCancelado(EstadoCurso estadoInvalido) {
        Curso curso = Curso.factory(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                estadoInvalido
        );

        assertThrows(CursoNoCerrableException.class, curso::finalizar);
        assertEquals(estadoInvalido, curso.getEstado());
    }
}
