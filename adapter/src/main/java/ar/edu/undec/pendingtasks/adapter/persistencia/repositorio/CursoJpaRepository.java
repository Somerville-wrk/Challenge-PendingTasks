package ar.edu.undec.pendingtasks.adapter.persistencia.repositorio;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CursoJpaRepository extends JpaRepository<CursoEntity, UUID> {

    boolean existsByCodigo(String codigo);
}
