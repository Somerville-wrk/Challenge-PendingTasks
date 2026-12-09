package ar.edu.undec.pendingtasks.core.puerto.entrada;

import ar.edu.undec.pendingtasks.core.casodeuso.CrearCursoCommand;
import ar.edu.undec.pendingtasks.core.dominio.Curso;

public interface CrearCursoInput {

    Curso ejecutar(CrearCursoCommand comando);
}
