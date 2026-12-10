package ar.edu.undec.pendingtasks.core.puerto.salida;

import ar.edu.undec.pendingtasks.core.dominio.Curso;

import java.util.Optional;
import java.util.UUID;

public interface CursoRepositorioPort {

    boolean existePorCodigo(String codigo);

    Optional<Curso> buscarPorId(UUID id);

    Curso guardar(Curso curso);
}
