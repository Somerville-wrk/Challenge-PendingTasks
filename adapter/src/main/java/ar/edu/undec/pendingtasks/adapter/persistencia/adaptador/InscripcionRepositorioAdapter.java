package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.InscripcionEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.InscripcionDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.CursoJpaRepository;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.InscripcionJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class InscripcionRepositorioAdapter implements InscripcionRepositorioPort {

    private final InscripcionJpaRepository inscripcionJpaRepository;
    private final CursoJpaRepository cursoJpaRepository;
    private final InscripcionDataMapper inscripcionDataMapper;

    public InscripcionRepositorioAdapter(
            InscripcionJpaRepository inscripcionJpaRepository,
            CursoJpaRepository cursoJpaRepository,
            InscripcionDataMapper inscripcionDataMapper
    ) {
        this.inscripcionJpaRepository = inscripcionJpaRepository;
        this.cursoJpaRepository = cursoJpaRepository;
        this.inscripcionDataMapper = inscripcionDataMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeActivaPorCursoYEmail(UUID cursoId, String estudianteEmail) {
        return inscripcionJpaRepository.existsByCursoIdAndEstudianteEmailAndEstadoNot(
                cursoId,
                estudianteEmail,
                EstadoInscripcion.CANCELADA
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long contarActivasPorCurso(UUID cursoId) {
        return inscripcionJpaRepository.countByCursoIdAndEstadoNot(
                cursoId,
                EstadoInscripcion.CANCELADA
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inscripcion> buscarConfirmadasPorCurso(UUID cursoId) {
        return inscripcionJpaRepository.buscarPorCursoIdYEstado(cursoId, EstadoInscripcion.CONFIRMADA)
                .stream()
                .map(inscripcionDataMapper::aDominio)
                .toList();
    }

    @Override
    @Transactional
    public Inscripcion guardar(Inscripcion inscripcion) {
        CursoEntity cursoRef = cursoJpaRepository.getReferenceById(inscripcion.getCurso().getId());
        InscripcionEntity entidad = inscripcionDataMapper.aEntidad(inscripcion, cursoRef);
        InscripcionEntity entidadGuardada = inscripcionJpaRepository.save(entidad);
        return inscripcionDataMapper.aDominio(entidadGuardada);
    }
}
