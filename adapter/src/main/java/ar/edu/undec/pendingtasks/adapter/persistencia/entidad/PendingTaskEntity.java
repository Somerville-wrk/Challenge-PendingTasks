package ar.edu.undec.pendingtasks.adapter.persistencia.entidad;

import ar.edu.undec.pendingtasks.core.dominio.EstadoTarea;
import ar.edu.undec.pendingtasks.core.dominio.TipoTarea;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pending_tasks")
public class PendingTaskEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 50)
    private TipoTarea tipo;

    @Column(name = "referencia_id", nullable = false)
    private UUID referenciaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoTarea estado;

    @Column(name = "mensaje_error", length = 1000)
    private String mensajeError;

    @Column(name = "resultado_json", columnDefinition = "TEXT")
    private String resultadoJson;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "finalizado_en")
    private LocalDateTime finalizadoEn;

    protected PendingTaskEntity() {
    }

    public PendingTaskEntity(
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
