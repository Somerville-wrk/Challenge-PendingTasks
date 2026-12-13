package ar.edu.undec.pendingtasks.core.puerto.salida;

import java.util.UUID;

public interface TaskDispatcherPort {

    void despachar(UUID taskId);
}
