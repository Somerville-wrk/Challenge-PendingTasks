package ar.edu.undec.pendingtasks.adapter.persistencia.repositorio;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.InscripcionEntity;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InscripcionJpaRepository extends JpaRepository<InscripcionEntity, UUID> {

    boolean existsByCursoIdAndEstudianteEmailAndEstadoNot(
            UUID cursoId,
            String estudianteEmail,
            EstadoInscripcion estado
    );

    long countByCursoIdAndEstadoNot(UUID cursoId, EstadoInscripcion estado);
}
