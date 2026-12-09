package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.excepcion.CursoDuplicadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrearCursoUseCaseTest {

    private static final String CODIGO_VALIDO = "CUR-001";
    private static final String TITULO_VALIDO = "Programación Avanzada I";
    private static final Integer CUPO_VALIDO = 30;
    private static final LocalDate FECHA_INICIO_VALIDA = LocalDate.of(2026, 3, 15);
    private static final BigDecimal ARANCEL_VALIDO = new BigDecimal("15000.00");

    @Mock
    private CursoRepositorioPort cursoRepositorioPort;

    private CrearCursoInput crearCursoUseCase;

    @BeforeEach
    void setUp() {
        crearCursoUseCase = new CrearCursoUseCase(cursoRepositorioPort);
    }

    @Test
    void debeCrearYGuardarCursoCuandoLosDatosSonValidosYElCodigoNoExiste() {
        CrearCursoCommand comando = new CrearCursoCommand(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.EN_CURSO
        );

        when(cursoRepositorioPort.existePorCodigo(CODIGO_VALIDO)).thenReturn(false);
        when(cursoRepositorioPort.guardar(any(Curso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Curso cursoCreado = crearCursoUseCase.ejecutar(comando);

        ArgumentCaptor<Curso> captor = ArgumentCaptor.forClass(Curso.class);
        verify(cursoRepositorioPort).existePorCodigo(CODIGO_VALIDO);
        verify(cursoRepositorioPort).guardar(captor.capture());

        Curso cursoPersistido = captor.getValue();
        assertNotNull(cursoCreado.getId());
        assertEquals(cursoPersistido.getId(), cursoCreado.getId());
        assertEquals(CODIGO_VALIDO, cursoCreado.getCodigo());
        assertEquals(TITULO_VALIDO, cursoCreado.getTitulo());
        assertEquals(CUPO_VALIDO, cursoCreado.getCupoMaximo());
        assertEquals(FECHA_INICIO_VALIDA, cursoCreado.getFechaInicio());
        assertEquals(ARANCEL_VALIDO, cursoCreado.getArancel());
        assertEquals(EstadoCurso.EN_CURSO, cursoCreado.getEstado());
    }

    @Test
    void debeAsignarEstadoPublicadoPorDefectoCuandoElEstadoEnCommandEsNulo() {
        CrearCursoCommand comando = new CrearCursoCommand(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                null
        );

        when(cursoRepositorioPort.existePorCodigo(CODIGO_VALIDO)).thenReturn(false);
        when(cursoRepositorioPort.guardar(any(Curso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Curso cursoCreado = crearCursoUseCase.ejecutar(comando);

        assertEquals(EstadoCurso.PUBLICADO, cursoCreado.getEstado());
    }

    @Test
    void debeLanzarCursoDuplicadoExceptionCuandoYaExisteUnCursoConElMismoCodigo() {
        CrearCursoCommand comando = new CrearCursoCommand(
                CODIGO_VALIDO,
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.PUBLICADO
        );

        when(cursoRepositorioPort.existePorCodigo(CODIGO_VALIDO)).thenReturn(true);

        CursoDuplicadoException excepcion = assertThrows(
                CursoDuplicadoException.class,
                () -> crearCursoUseCase.ejecutar(comando)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verify(cursoRepositorioPort).existePorCodigo(CODIGO_VALIDO);
        verify(cursoRepositorioPort, never()).guardar(any());
    }

    @Test
    void debeLanzarCursoInvalidoExceptionSinConsultarRepositorioCuandoElComandoEsNulo() {
        assertThrows(
                CursoInvalidoException.class,
                () -> crearCursoUseCase.ejecutar(null)
        );

        verifyNoInteractions(cursoRepositorioPort);
    }

    @Test
    void debePropagarCursoInvalidoExceptionSinConsultarRepositorioCuandoLosDatosSonInvalidos() {
        CrearCursoCommand comandoInvalido = new CrearCursoCommand(
                "CODIGO-MAL",
                TITULO_VALIDO,
                CUPO_VALIDO,
                FECHA_INICIO_VALIDA,
                ARANCEL_VALIDO,
                EstadoCurso.PUBLICADO
        );

        assertThrows(
                CursoInvalidoException.class,
                () -> crearCursoUseCase.ejecutar(comandoInvalido)
        );

        verifyNoInteractions(cursoRepositorioPort);
    }
}
