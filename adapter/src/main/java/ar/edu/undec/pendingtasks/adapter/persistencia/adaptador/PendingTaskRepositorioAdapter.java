package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.PendingTaskEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.PendingTaskDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.PendingTaskJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.PendingTask;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import ar.edu.undec.pendingtasks.core.puerto.salida.PendingTaskRepositorioPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PendingTaskRepositorioAdapter implements PendingTaskRepositorioPort {

    private static final List<EstadoTarea> ESTADOS_ACTIVOS =
            List.of(EstadoTarea.PENDING, EstadoTarea.PROCESSING);

    private final PendingTaskJpaRepository pendingTaskJpaRepository;
    private final PendingTaskDataMapper pendingTaskDataMapper;

    public PendingTaskRepositorioAdapter(
            PendingTaskJpaRepository pendingTaskJpaRepository,
            PendingTaskDataMapper pendingTaskDataMapper
    ) {
        this.pendingTaskJpaRepository = pendingTaskJpaRepository;
        this.pendingTaskDataMapper = pendingTaskDataMapper;
    }

    @Override
    @Transactional
    public PendingTask guardar(PendingTask tarea) {
        PendingTaskEntity entidad = pendingTaskDataMapper.aEntidad(tarea);
        PendingTaskEntity entidadGuardada = pendingTaskJpaRepository.saveAndFlush(entidad);
        return pendingTaskDataMapper.aDominio(entidadGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PendingTask> buscarPorId(UUID id) {
        return pendingTaskJpaRepository.findById(id)
                .map(pendingTaskDataMapper::aDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeActivaPorReferenciaYTipo(UUID referenciaId, TipoTarea tipo) {
        return pendingTaskJpaRepository.existsByReferenciaIdAndTipoAndEstadoIn(
                referenciaId,
                tipo,
                ESTADOS_ACTIVOS
        );
    }
}
