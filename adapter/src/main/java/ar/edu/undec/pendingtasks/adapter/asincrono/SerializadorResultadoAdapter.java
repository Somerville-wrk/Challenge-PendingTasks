package ar.edu.undec.pendingtasks.adapter.asincrono;

import ar.edu.undec.pendingtasks.core.dominio.ResumenCierreActa;
import ar.edu.undec.pendingtasks.core.puerto.salida.SerializadorResultadoPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class SerializadorResultadoAdapter implements SerializadorResultadoPort {

    private final ObjectMapper objectMapper;

    public SerializadorResultadoAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String serializar(ResumenCierreActa resumen) {
        try {
            return objectMapper.writeValueAsString(resumen);
        } catch (JsonProcessingException excepcion) {
            throw new IllegalStateException("Error al serializar el resumen de cierre de acta a JSON", excepcion);
        }
    }
}
