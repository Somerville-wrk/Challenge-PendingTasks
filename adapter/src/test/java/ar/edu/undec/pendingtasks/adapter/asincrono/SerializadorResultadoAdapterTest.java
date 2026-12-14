package ar.edu.undec.pendingtasks.adapter.asincrono;

import ar.edu.undec.pendingtasks.core.dominio.ResumenCierreActa;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SerializadorResultadoAdapterTest {

    @Test
    void debeSerializarResumenCierreActaAJsonValido() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        SerializadorResultadoAdapter adapter = new SerializadorResultadoAdapter(objectMapper);
        UUID cursoId = UUID.randomUUID();
        ResumenCierreActa resumen = new ResumenCierreActa(
                cursoId,
                "CUR-001",
                12L,
                new BigDecimal("180000.50")
        );

        String json = adapter.serializar(resumen);

        JsonNode nodo = objectMapper.readTree(json);
        assertEquals(cursoId.toString(), nodo.get("cursoId").asText());
        assertEquals("CUR-001", nodo.get("cursoCodigo").asText());
        assertEquals(12L, nodo.get("alumnosRegulares").asLong());
        assertEquals(0, new BigDecimal("180000.50").compareTo(nodo.get("totalRecaudado").decimalValue()));
    }

    @Test
    void debeLanzarIllegalStateExceptionCuandoJacksonFallaAlSerializar() throws Exception {
        ObjectMapper objectMapperMock = mock(ObjectMapper.class);
        when(objectMapperMock.writeValueAsString(any()))
                .thenThrow(new JsonProcessingException("Error simulado") { });

        SerializadorResultadoAdapter adapter = new SerializadorResultadoAdapter(objectMapperMock);
        ResumenCierreActa resumen = new ResumenCierreActa(
                UUID.randomUUID(),
                "CUR-002",
                0L,
                BigDecimal.ZERO
        );

        assertThrows(IllegalStateException.class, () -> adapter.serializar(resumen));
    }
}
