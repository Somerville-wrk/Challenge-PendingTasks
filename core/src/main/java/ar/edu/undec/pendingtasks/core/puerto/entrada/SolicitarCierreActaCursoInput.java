package ar.edu.undec.pendingtasks.core.puerto.entrada;

import ar.edu.undec.pendingtasks.core.dominio.PendingTask;

import java.util.UUID;

public interface SolicitarCierreActaCursoInput {

    PendingTask ejecutar(UUID cursoId);
}
