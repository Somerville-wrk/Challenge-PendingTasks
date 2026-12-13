package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TransicionTareaInvalidaException;

import java.time.LocalDateTime;
import java.util.UUID;

public class PendingTask {

    private static final String MENSAJE_ERROR_POR_DEFECTO =
            "Error inesperado durante el procesamiento de la tarea";

    private final UUID id;
    private final TipoTarea tipo;
    private final UUID referenciaId;
    private EstadoTarea estado;
    private String mensajeError;
    private String resultadoJson;
    private final LocalDateTime creadoEn;
    private LocalDateTime finalizadoEn;

    private PendingTask(
            UUID id,
            TipoTarea tipo,
            UUID referenciaId,
            EstadoTarea estado,
            String mensajeError,
            String resultadoJson,
            LocalDateTime creadoEn,
            LocalDateTime finalizadoEn
    ) {
        this.id = id;
        this.tipo = tipo;
        this.referenciaId = referenciaId;
        this.estado = estado;
        this.mensajeError = mensajeError;
        this.resultadoJson = resultadoJson;
        this.creadoEn = creadoEn;
        this.finalizadoEn = finalizadoEn;
    }

    public static PendingTask factory(TipoTarea tipo, UUID referenciaId) {
        return reconstituir(
                UUID.randomUUID(),
                tipo,
                referenciaId,
                EstadoTarea.PENDING,
                null,
                null,
                LocalDateTime.now(),
                null
        );
    }

    public static PendingTask reconstituir(
            UUID id,
            TipoTarea tipo,
            UUID referenciaId,
            EstadoTarea estado,
            String mensajeError,
            String resultadoJson,
            LocalDateTime creadoEn,
            LocalDateTime finalizadoEn
    ) {
        if (id == null) {
            throw new TareaInvalidaException("El identificador de la tarea es obligatorio");
        }
        if (tipo == null) {
            throw new TareaInvalidaException("El tipo de tarea es obligatorio");
        }
        if (referenciaId == null) {
            throw new TareaInvalidaException("El identificador de referencia de la tarea es obligatorio");
        }
        if (estado == null) {
            throw new TareaInvalidaException("El estado de la tarea es obligatorio");
        }
        if (creadoEn == null) {
            throw new TareaInvalidaException("La fecha de creación de la tarea es obligatoria");
        }

        return new PendingTask(
                id,
                tipo,
                referenciaId,
                estado,
                mensajeError,
                resultadoJson,
                creadoEn,
                finalizadoEn
        );
    }

    public void iniciarProcesamiento() {
        if (esTerminal()) {
            throw new TransicionTareaInvalidaException(
                    "La tarea " + id + " ya alcanzó el estado terminal " + estado + " y no puede volver a ejecutarse"
            );
        }
        if (this.estado != EstadoTarea.PENDING) {
            throw new TransicionTareaInvalidaException(
                    "La tarea " + id + " no puede iniciar procesamiento desde estado " + estado
            );
        }
        this.estado = EstadoTarea.PROCESSING;
    }

    public void completar(String resultadoJson) {
        validarEnProcesamiento("completar");
        if (resultadoJson == null || resultadoJson.isBlank()) {
            throw new TareaInvalidaException("El resultado JSON es obligatorio para completar la tarea");
        }
        this.estado = EstadoTarea.COMPLETED;
        this.resultadoJson = resultadoJson;
        this.mensajeError = null;
        this.finalizadoEn = LocalDateTime.now();
    }

    public void fallar(String mensajeError) {
        validarEnProcesamiento("marcar como fallida");
        this.estado = EstadoTarea.FAILED;
        this.mensajeError = (mensajeError == null || mensajeError.isBlank())
                ? MENSAJE_ERROR_POR_DEFECTO
                : mensajeError.trim();
        this.finalizadoEn = LocalDateTime.now();
    }

    private boolean esTerminal() {
        return this.estado == EstadoTarea.COMPLETED || this.estado == EstadoTarea.FAILED;
    }

    private void validarEnProcesamiento(String accion) {
        if (esTerminal()) {
            throw new TransicionTareaInvalidaException(
                    "No se puede " + accion + " la tarea " + id + " porque ya está en estado terminal " + estado
            );
        }
        if (this.estado != EstadoTarea.PROCESSING) {
            throw new TransicionTareaInvalidaException(
                    "No se puede " + accion + " la tarea " + id + " desde el estado " + estado
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public TipoTarea getTipo() {
        return tipo;
    }

    public UUID getReferenciaId() {
        return referenciaId;
    }

    public EstadoTarea getEstado() {
        return estado;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public String getResultadoJson() {
        return resultadoJson;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getFinalizadoEn() {
        return finalizadoEn;
    }
}
