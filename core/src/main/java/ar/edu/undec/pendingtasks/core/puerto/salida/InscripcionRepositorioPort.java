package ar.edu.undec.pendingtasks.core.puerto.salida;

import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;

import java.util.UUID;

public interface InscripcionRepositorioPort {

    boolean existeActivaPorCursoYEmail(UUID cursoId, String estudianteEmail);

    long contarActivasPorCurso(UUID cursoId);

    Inscripcion guardar(Inscripcion inscripcion);
}
