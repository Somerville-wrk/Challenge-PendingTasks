package ar.edu.undec.pendingtasks.core.casodeuso;

import ar.edu.undec.pendingtasks.core.dominio.Curso;
import ar.edu.undec.pendingtasks.core.excepcion.CursoDuplicadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.puerto.entrada.CrearCursoInput;
import ar.edu.undec.pendingtasks.core.puerto.salida.CursoRepositorioPort;

import java.util.Objects;

public class CrearCursoUseCase implements CrearCursoInput {

    private final CursoRepositorioPort cursoRepositorioPort;

    public CrearCursoUseCase(CursoRepositorioPort cursoRepositorioPort) {
        this.cursoRepositorioPort = Objects.requireNonNull(
                cursoRepositorioPort,
                "El repositorio de cursos es obligatorio"
        );
    }

    @Override
    public Curso ejecutar(CrearCursoCommand comando) {
        if (comando == null) {
            throw new CursoInvalidoException("Los datos para crear el curso son obligatorios");
        }

        Curso curso = Curso.factory(
                comando.codigo(),
                comando.titulo(),
                comando.cupoMaximo(),
                comando.fechaInicio(),
                comando.arancel(),
                comando.estado()
        );

        if (cursoRepositorioPort.existePorCodigo(curso.getCodigo())) {
            throw new CursoDuplicadoException(curso.getCodigo());
        }

        return cursoRepositorioPort.guardar(curso);
    }
}
