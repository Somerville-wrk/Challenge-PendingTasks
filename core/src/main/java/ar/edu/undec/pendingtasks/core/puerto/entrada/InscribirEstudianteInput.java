package ar.edu.undec.pendingtasks.core.puerto.entrada;

import ar.edu.undec.pendingtasks.core.casodeuso.InscribirEstudianteCommand;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;

public interface InscribirEstudianteInput {

    Inscripcion ejecutar(InscribirEstudianteCommand comando);
}
