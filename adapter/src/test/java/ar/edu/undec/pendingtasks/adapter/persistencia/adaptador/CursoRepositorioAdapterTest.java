package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.CursoDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.CursoJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({CursoDataMapper.class, CursoRepositorioAdapter.class})
@ActiveProfiles("test")
class CursoRepositorioAdapterTest {

    @Autowired
    private CursoRepositorioAdapter cursoRepositorioAdapter;

    @Autowired
    private CursoJpaRepository cursoJpaRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void debeGuardarCursoYPreservarSuIdYAtributosEnBaseDeDatos() {
        Curso curso = Curso.factory(
                "CUR-001",
                "Programación Avanzada I",
                35,
                LocalDate.of(2026, 4, 1),
                new BigDecimal("18500.50"),
                EstadoCurso.EN_CURSO
        );

        Curso guardado = cursoRepositorioAdapter.guardar(curso);
        entityManager.flush();
        entityManager.clear();

        assertEquals(curso.getId(), guardado.getId());
        assertEquals("CUR-001", guardado.getCodigo());
        assertEquals("Programación Avanzada I", guardado.getTitulo());
        assertEquals(35, guardado.getCupoMaximo());
        assertEquals(LocalDate.of(2026, 4, 1), guardado.getFechaInicio());
        assertEquals(0, new BigDecimal("18500.50").compareTo(guardado.getArancel()));
        assertEquals(EstadoCurso.EN_CURSO, guardado.getEstado());

        CursoEntity entidadPersistida = cursoJpaRepository.findById(curso.getId()).orElse(null);
        assertNotNull(entidadPersistida);
        assertEquals(curso.getId(), entidadPersistida.getId());
        assertEquals("CUR-001", entidadPersistida.getCodigo());
        assertEquals(EstadoCurso.EN_CURSO, entidadPersistida.getEstado());
    }

    @Test
    void debeVerificarExistenciaPorCodigoCorrectamente() {
        assertFalse(cursoRepositorioAdapter.existePorCodigo("CUR-002"));

        Curso curso = Curso.factory(
                "CUR-002",
                "Bases de Datos II",
                40,
                LocalDate.of(2026, 5, 10),
                BigDecimal.ZERO,
                EstadoCurso.PUBLICADO
        );
        cursoRepositorioAdapter.guardar(curso);
        entityManager.flush();

        assertTrue(cursoRepositorioAdapter.existePorCodigo("CUR-002"));
    }

    @Test
    void debeRechazarCodigoDuplicadoPorRestriccionUnicaEnBaseDeDatos() {
        Curso primero = Curso.factory(
                "CUR-003",
                "Arquitectura de Software",
                25,
                LocalDate.of(2026, 6, 1),
                new BigDecimal("12000.00"),
                EstadoCurso.PUBLICADO
        );
        Curso duplicado = Curso.factory(
                "CUR-003",
                "Otro Curso Con Mismo Código",
                20,
                LocalDate.of(2026, 7, 1),
                new BigDecimal("10000.00"),
                EstadoCurso.BORRADOR
        );

        cursoRepositorioAdapter.guardar(primero);
        cursoJpaRepository.flush();

        assertThrows(DataIntegrityViolationException.class, () -> {
            cursoRepositorioAdapter.guardar(duplicado);
            cursoJpaRepository.flush();
        });
    }

    @Test
    void debeBuscarCursoPorIdCuandoExisteEnBaseDeDatos() {
        Curso curso = Curso.factory(
                "CUR-004",
                "Sistemas Distribuidos",
                30,
                LocalDate.of(2026, 8, 1),
                new BigDecimal("20000.00"),
                EstadoCurso.PUBLICADO
        );
        cursoRepositorioAdapter.guardar(curso);
        entityManager.flush();
        entityManager.clear();

        Optional<Curso> encontrado = cursoRepositorioAdapter.buscarPorId(curso.getId());

        assertTrue(encontrado.isPresent());
        assertEquals(curso.getId(), encontrado.get().getId());
        assertEquals("CUR-004", encontrado.get().getCodigo());
        assertEquals("Sistemas Distribuidos", encontrado.get().getTitulo());
        assertEquals(EstadoCurso.PUBLICADO, encontrado.get().getEstado());
    }

    @Test
    void debeRetornarVacioCuandoElCursoNoExistePorId() {
        Optional<Curso> resultado = cursoRepositorioAdapter.buscarPorId(UUID.randomUUID());

        assertTrue(resultado.isEmpty());
    }
}
