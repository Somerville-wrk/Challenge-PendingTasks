package ar.edu.undec.pendingtasks.adapter.persistencia.repositorio;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.PendingTaskEntity;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface PendingTaskJpaRepository extends JpaRepository<PendingTaskEntity, UUID> {

    boolean existsByReferenciaIdAndTipoAndEstadoIn(
            UUID referenciaId,
            TipoTarea tipo,
            Collection<EstadoTarea> estados
    );
}
