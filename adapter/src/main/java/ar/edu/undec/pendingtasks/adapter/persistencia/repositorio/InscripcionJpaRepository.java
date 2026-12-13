package ar.edu.undec.pendingtasks.adapter.persistencia.repositorio;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.InscripcionEntity;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface InscripcionJpaRepository extends JpaRepository<InscripcionEntity, UUID> {

    boolean existsByCursoIdAndEstudianteEmailAndEstadoNot(
            UUID cursoId,
            String estudianteEmail,
            EstadoInscripcion estado
    );

    long countByCursoIdAndEstadoNot(UUID cursoId, EstadoInscripcion estado);

    @Query("SELECT i FROM InscripcionEntity i JOIN FETCH i.curso WHERE i.curso.id = :cursoId AND i.estado = :estado")
    List<InscripcionEntity> buscarPorCursoIdYEstado(
            @Param("cursoId") UUID cursoId,
            @Param("estado") EstadoInscripcion estado
    );
}
