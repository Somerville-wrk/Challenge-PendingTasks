package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import ar.edu.undec.pendingtasks.core.excepcion.CupoAgotadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoInscribibleException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionDuplicadaException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.InscribirEstudianteInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;
import ar.edu.undec.pendingtasks.core.puerto.salida.InscripcionRepositorioPort;

import java.util.Objects;

public class InscribirEstudianteUseCase implements InscribirEstudianteInput {

    private final CursoRepositorioPort cursoRepositorioPort;
    private final InscripcionRepositorioPort inscripcionRepositorioPort;

    public InscribirEstudianteUseCase(
            CursoRepositorioPort cursoRepositorioPort,
            InscripcionRepositorioPort inscripcionRepositorioPort
    ) {
        this.cursoRepositorioPort = Objects.requireNonNull(
                cursoRepositorioPort,
                "El repositorio de cursos es obligatorio"
        );
        this.inscripcionRepositorioPort = Objects.requireNonNull(
                inscripcionRepositorioPort,
                "El repositorio de inscripciones es obligatorio"
        );
    }

    @Override
    public Inscripcion ejecutar(InscribirEstudianteCommand comando) {
        if (comando == null || comando.cursoId() == null) {
            throw new InscripcionInvalidaException("Los datos y el identificador del curso son obligatorios");
        }

        Curso curso = cursoRepositorioPort.buscarPorId(comando.cursoId())
                .orElseThrow(() -> new CursoNoEncontradoException(comando.cursoId()));

        if (!curso.admiteInscripciones()) {
            throw new CursoNoInscribibleException(curso.getId(), curso.getEstado());
        }

        Inscripcion inscripcion = Inscripcion.factory(
                curso,
                comando.estudianteEmail(),
                comando.estudianteNombre(),
                comando.montoAbonado()
        );

        if (inscripcionRepositorioPort.existeActivaPorCursoYEmail(curso.getId(), inscripcion.getEstudianteEmail())) {
            throw new InscripcionDuplicadaException(curso.getId(), inscripcion.getEstudianteEmail());
        }

        long inscripcionesActivas = inscripcionRepositorioPort.contarActivasPorCurso(curso.getId());
        if (inscripcionesActivas >= curso.getCupoMaximo()) {
            throw new CupoAgotadoException(curso.getId(), curso.getCupoMaximo());
        }

        return inscripcionRepositorioPort.guardar(inscripcion);
    }
}
