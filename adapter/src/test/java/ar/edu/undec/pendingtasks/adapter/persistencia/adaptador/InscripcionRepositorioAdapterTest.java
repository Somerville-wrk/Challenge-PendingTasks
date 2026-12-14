package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.InscripcionEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.CursoDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.InscripcionDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.InscripcionJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        CursoDataMapper.class,
        CursoRepositorioAdapter.class,
        InscripcionDataMapper.class,
        InscripcionRepositorioAdapter.class
})
@ActiveProfiles("test")
class InscripcionRepositorioAdapterTest {

    @Autowired
    private CursoRepositorioAdapter cursoRepositorioAdapter;

    @Autowired
    private InscripcionRepositorioAdapter inscripcionRepositorioAdapter;

    @Autowired
    private InscripcionJpaRepository inscripcionJpaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Curso persistirCurso(String codigo) {
        Curso curso = Curso.factory(
                codigo,
                "Programación Avanzada I",
                30,
                LocalDate.of(2026, 4, 1),
                new BigDecimal("15000.00"),
                EstadoCurso.PUBLICADO
        );
        Curso guardado = cursoRepositorioAdapter.guardar(curso);
        entityManager.flush();
        return guardado;
    }

    @Test
    void debeGuardarInscripcionAsociadaACursoYPreservarSusAtributos() {
        Curso curso = persistirCurso("CUR-101");
        Inscripcion inscripcion = Inscripcion.factory(
                curso,
                "ana.garcia@undec.edu.ar",
                "Ana García",
                new BigDecimal("15000.00")
        );

        Inscripcion guardada = inscripcionRepositorioAdapter.guardar(inscripcion);
        entityManager.flush();
        entityManager.clear();

        assertEquals(inscripcion.getId(), guardada.getId());
        assertEquals(curso.getId(), guardada.getCurso().getId());
        assertEquals("ana.garcia@undec.edu.ar", guardada.getEstudianteEmail());
        assertEquals("Ana García", guardada.getEstudianteNombre());
        assertEquals(EstadoInscripcion.CONFIRMADA, guardada.getEstado());
        assertEquals(0, new BigDecimal("15000.00").compareTo(guardada.getMontoAbonado()));

        InscripcionEntity entidadPersistida = inscripcionJpaRepository.findById(inscripcion.getId()).orElse(null);
        assertNotNull(entidadPersistida);
        assertEquals(curso.getId(), entidadPersistida.getCurso().getId());
        assertEquals(EstadoInscripcion.CONFIRMADA, entidadPersistida.getEstado());
    }

    @Test
    void debeVerificarExistenciaActivaPorCursoYEmailIgnorandoCanceladas() {
        Curso curso = persistirCurso("CUR-102");
        String email = "juan.perez@undec.edu.ar";

        assertFalse(inscripcionRepositorioAdapter.existeActivaPorCursoYEmail(curso.getId(), email));

        Inscripcion cancelada = Inscripcion.reconstituir(
                UUID.randomUUID(),
                curso,
                email,
                "Juan Pérez",
                LocalDateTime.of(2026, 3, 1, 10, 0),
                EstadoInscripcion.CANCELADA,
                BigDecimal.ZERO
        );
        inscripcionRepositorioAdapter.guardar(cancelada);
        entityManager.flush();

        assertFalse(inscripcionRepositorioAdapter.existeActivaPorCursoYEmail(curso.getId(), email));

        Inscripcion activa = Inscripcion.factory(
                curso,
                email,
                "Juan Pérez",
                new BigDecimal("5000.00")
        );
        inscripcionRepositorioAdapter.guardar(activa);
        entityManager.flush();

        assertTrue(inscripcionRepositorioAdapter.existeActivaPorCursoYEmail(curso.getId(), email));
    }

    @Test
    void debeContarInscripcionesActivasIgnorandoCanceladas() {
        Curso curso = persistirCurso("CUR-103");

        Inscripcion confirmada = Inscripcion.factory(
                curso,
                "uno@undec.edu.ar",
                "Estudiante Uno",
                new BigDecimal("15000.00")
        );
        Inscripcion pendiente = Inscripcion.factory(
                curso,
                "dos@undec.edu.ar",
                "Estudiante Dos",
                new BigDecimal("5000.00")
        );
        Inscripcion cancelada = Inscripcion.reconstituir(
                UUID.randomUUID(),
                curso,
                "tres@undec.edu.ar",
                "Estudiante Tres",
                LocalDateTime.of(2026, 3, 2, 11, 30),
                EstadoInscripcion.CANCELADA,
                BigDecimal.ZERO
        );

        inscripcionRepositorioAdapter.guardar(confirmada);
        inscripcionRepositorioAdapter.guardar(pendiente);
        inscripcionRepositorioAdapter.guardar(cancelada);
        entityManager.flush();

        assertEquals(2L, inscripcionRepositorioAdapter.contarActivasPorCurso(curso.getId()));
    }

    @Test
    void debeBuscarSoloInscripcionesConfirmadasDelCursoConSuCursoCargado() {
        Curso curso = persistirCurso("CUR-104");
        Curso otroCurso = persistirCurso("CUR-105");

        Inscripcion confirmada1 = Inscripcion.factory(
                curso,
                "confirmada1@undec.edu.ar",
                "Alumna Uno",
                new BigDecimal("15000.00")
        );
        Inscripcion confirmada2 = Inscripcion.factory(
                curso,
                "confirmada2@undec.edu.ar",
                "Alumno Dos",
                new BigDecimal("15000.00")
        );
        Inscripcion pendiente = Inscripcion.factory(
                curso,
                "pendiente@undec.edu.ar",
                "Alumno Tres",
                new BigDecimal("5000.00")
        );
        Inscripcion cancelada = Inscripcion.reconstituir(
                UUID.randomUUID(),
                curso,
                "cancelada@undec.edu.ar",
                "Alumno Cuatro",
                LocalDateTime.of(2026, 3, 2, 12, 0),
                EstadoInscripcion.CANCELADA,
                BigDecimal.ZERO
        );
        Inscripcion confirmadaOtroCurso = Inscripcion.factory(
                otroCurso,
                "otro@undec.edu.ar",
                "Alumno Otro Curso",
                new BigDecimal("15000.00")
        );

        inscripcionRepositorioAdapter.guardar(confirmada1);
        inscripcionRepositorioAdapter.guardar(confirmada2);
        inscripcionRepositorioAdapter.guardar(pendiente);
        inscripcionRepositorioAdapter.guardar(cancelada);
        inscripcionRepositorioAdapter.guardar(confirmadaOtroCurso);
        entityManager.flush();
        entityManager.clear();

        List<Inscripcion> confirmadas = inscripcionRepositorioAdapter.buscarConfirmadasPorCurso(curso.getId());

        assertEquals(2, confirmadas.size());
        assertTrue(confirmadas.stream().allMatch(i -> i.getEstado() == EstadoInscripcion.CONFIRMADA));
        assertTrue(confirmadas.stream().allMatch(i -> i.getCurso().getId().equals(curso.getId())));
        assertTrue(confirmadas.stream().allMatch(i -> i.getCurso().getCodigo().equals("CUR-104")));
    }
}
