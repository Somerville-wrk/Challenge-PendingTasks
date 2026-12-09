package ar.edu.undec.pendingtasks.core.puerto.salida;

import ar.edu.undec.pendingtasks.core.dominio.Curso;

public interface CursoRepositorioPort {

    boolean existePorCodigo(String codigo);

    Curso guardar(Curso curso);
}
