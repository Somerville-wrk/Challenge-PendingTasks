package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.excepcion.CupoAgotadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoInscribibleException;
import ar.edu.undec.pendingtasks.core.excepcion.DominioException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionDuplicadaException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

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
class InscribirEstudianteUseCaseTest {

    private static final String EMAIL_ESTUDIANTE = "ana.garcia@undec.edu.ar";
    private static final String NOMBRE_ESTUDIANTE = "Ana García";
    private static final BigDecimal ARANCEL_CURSO = new BigDecimal("15000.00");

    @Mock
    private CursoRepositorioPort cursoRepositorioPort;

    @Mock
    private InscripcionRepositorioPort inscripcionRepositorioPort;

    private InscribirEstudianteInput inscribirEstudianteUseCase;

    @BeforeEach
    void setUp() {
        inscribirEstudianteUseCase = new InscribirEstudianteUseCase(
                cursoRepositorioPort,
                inscripcionRepositorioPort
        );
    }

    private Curso crearCurso(EstadoCurso estado, int cupoMaximo) {
        return Curso.factory(
                "CUR-001",
                "Programación Avanzada I",
                cupoMaximo,
                LocalDate.of(2026, 3, 15),
                ARANCEL_CURSO,
                estado
        );
    }

    @Test
    void debeInscribirEstudianteCuandoElCursoExisteAdmiteInscripcionesYHayCupo() {
        Curso curso = crearCurso(EstadoCurso.PUBLICADO, 30);
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                curso.getId(),
                "  Ana.Garcia@UNdeC.edu.ar  ",
                "  Ana García  ",
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.existeActivaPorCursoYEmail(curso.getId(), EMAIL_ESTUDIANTE))
                .thenReturn(false);
        when(inscripcionRepositorioPort.contarActivasPorCurso(curso.getId())).thenReturn(10L);
        when(inscripcionRepositorioPort.guardar(any(Inscripcion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Inscripcion resultado = inscribirEstudianteUseCase.ejecutar(comando);

        ArgumentCaptor<Inscripcion> captor = ArgumentCaptor.forClass(Inscripcion.class);
        verify(cursoRepositorioPort).buscarPorId(curso.getId());
        verify(inscripcionRepositorioPort).existeActivaPorCursoYEmail(curso.getId(), EMAIL_ESTUDIANTE);
        verify(inscripcionRepositorioPort).contarActivasPorCurso(curso.getId());
        verify(inscripcionRepositorioPort).guardar(captor.capture());

        Inscripcion persistida = captor.getValue();
        assertNotNull(resultado.getId());
        assertEquals(persistida.getId(), resultado.getId());
        assertEquals(curso, resultado.getCurso());
        assertEquals(EMAIL_ESTUDIANTE, resultado.getEstudianteEmail());
        assertEquals(NOMBRE_ESTUDIANTE, resultado.getEstudianteNombre());
        assertEquals(EstadoInscripcion.CONFIRMADA, resultado.getEstado());
        assertEquals(ARANCEL_CURSO, resultado.getMontoAbonado());
    }

    @Test
    void debeRegistrarInscripcionPendientePagoCuandoAbonaMenosQueElArancel() {
        Curso curso = crearCurso(EstadoCurso.EN_CURSO, 20);
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                curso.getId(),
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                new BigDecimal("5000.00")
        );

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.existeActivaPorCursoYEmail(curso.getId(), EMAIL_ESTUDIANTE))
                .thenReturn(false);
        when(inscripcionRepositorioPort.contarActivasPorCurso(curso.getId())).thenReturn(0L);
        when(inscripcionRepositorioPort.guardar(any(Inscripcion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Inscripcion resultado = inscribirEstudianteUseCase.ejecutar(comando);

        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, resultado.getEstado());
        assertEquals(new BigDecimal("5000.00"), resultado.getMontoAbonado());
    }

    @Test
    void debeLanzarCursoNoEncontradoExceptionCuandoElCursoNoExiste() {
        UUID cursoIdInexistente = UUID.randomUUID();
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                cursoIdInexistente,
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(cursoIdInexistente)).thenReturn(Optional.empty());

        CursoNoEncontradoException excepcion = assertThrows(
                CursoNoEncontradoException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comando)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verifyNoInteractions(inscripcionRepositorioPort);
    }

    @Test
    void debeLanzarCursoNoInscribibleExceptionCuandoElCursoNoAdmiteInscripciones() {
        Curso cursoFinalizado = crearCurso(EstadoCurso.FINALIZADO, 30);
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                cursoFinalizado.getId(),
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(cursoFinalizado.getId())).thenReturn(Optional.of(cursoFinalizado));

        CursoNoInscribibleException excepcion = assertThrows(
                CursoNoInscribibleException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comando)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verifyNoInteractions(inscripcionRepositorioPort);
    }

    @Test
    void debeLanzarInscripcionDuplicadaExceptionSinPersistirCuandoElEstudianteYaEstaInscripto() {
        Curso curso = crearCurso(EstadoCurso.PUBLICADO, 30);
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                curso.getId(),
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.existeActivaPorCursoYEmail(curso.getId(), EMAIL_ESTUDIANTE))
                .thenReturn(true);

        InscripcionDuplicadaException excepcion = assertThrows(
                InscripcionDuplicadaException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comando)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verify(inscripcionRepositorioPort, never()).guardar(any());
    }

    @Test
    void debeLanzarCupoAgotadoExceptionSinPersistirCuandoElCursoAlcanzoSuCupoMaximo() {
        Curso curso = crearCurso(EstadoCurso.PUBLICADO, 25);
        InscribirEstudianteCommand comando = new InscribirEstudianteCommand(
                curso.getId(),
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));
        when(inscripcionRepositorioPort.existeActivaPorCursoYEmail(curso.getId(), EMAIL_ESTUDIANTE))
                .thenReturn(false);
        when(inscripcionRepositorioPort.contarActivasPorCurso(curso.getId())).thenReturn(25L);

        CupoAgotadoException excepcion = assertThrows(
                CupoAgotadoException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comando)
        );

        assertInstanceOf(DominioException.class, excepcion);
        verify(inscripcionRepositorioPort, never()).guardar(any());
    }

    @Test
    void debeLanzarInscripcionInvalidaExceptionSinConsultarRepositoriosCuandoElComandoEsNulo() {
        assertThrows(
                InscripcionInvalidaException.class,
                () -> inscribirEstudianteUseCase.ejecutar(null)
        );

        verifyNoInteractions(cursoRepositorioPort, inscripcionRepositorioPort);
    }

    @Test
    void debeLanzarInscripcionInvalidaExceptionSinConsultarRepositoriosCuandoElCursoIdEsNulo() {
        InscribirEstudianteCommand comandoSinCursoId = new InscribirEstudianteCommand(
                null,
                EMAIL_ESTUDIANTE,
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        assertThrows(
                InscripcionInvalidaException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comandoSinCursoId)
        );

        verifyNoInteractions(cursoRepositorioPort, inscripcionRepositorioPort);
    }

    @Test
    void debePropagarInscripcionInvalidaExceptionSinConsultarRepositorioDeInscripcionesCuandoLosDatosSonInvalidos() {
        Curso curso = crearCurso(EstadoCurso.PUBLICADO, 30);
        InscribirEstudianteCommand comandoConEmailInvalido = new InscribirEstudianteCommand(
                curso.getId(),
                "email-invalido",
                NOMBRE_ESTUDIANTE,
                ARANCEL_CURSO
        );

        when(cursoRepositorioPort.buscarPorId(curso.getId())).thenReturn(Optional.of(curso));

        assertThrows(
                InscripcionInvalidaException.class,
                () -> inscribirEstudianteUseCase.ejecutar(comandoConEmailInvalido)
        );

        verifyNoInteractions(inscripcionRepositorioPort);
    }
}
