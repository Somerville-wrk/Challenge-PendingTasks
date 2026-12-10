package ar.edu.undec.pendingtasks.adapter.persistencia.adaptador;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.mapper.CursoDataMapper;
import ar.edu.undec.pendingtasks.adapter.persistencia.repositorio.CursoJpaRepository;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class CursoRepositorioAdapter implements CursoRepositorioPort {

    private final CursoJpaRepository cursoJpaRepository;
    private final CursoDataMapper cursoDataMapper;

    public CursoRepositorioAdapter(
            CursoJpaRepository cursoJpaRepository,
            CursoDataMapper cursoDataMapper
    ) {
        this.cursoJpaRepository = cursoJpaRepository;
        this.cursoDataMapper = cursoDataMapper;
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return cursoJpaRepository.existsByCodigo(codigo);
    }

    @Override
    public Optional<Curso> buscarPorId(UUID id) {
        return cursoJpaRepository.findById(id)
                .map(cursoDataMapper::aDominio);
    }

    @Override
    public Curso guardar(Curso curso) {
        CursoEntity entidad = cursoDataMapper.aEntidad(curso);
        CursoEntity entidadGuardada = cursoJpaRepository.save(entidad);
        return cursoDataMapper.aDominio(entidadGuardada);
    }
}
