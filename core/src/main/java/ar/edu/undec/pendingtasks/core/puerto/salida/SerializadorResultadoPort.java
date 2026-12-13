package ar.edu.undec.pendingtasks.core.puerto.salida;

import ar.edu.undec.pendingtasks.core.dominio.ResumenCierreActa;

public interface SerializadorResultadoPort {

    String serializar(ResumenCierreActa resumen);
}
