package ar.edu.undec.pendingtasks.adapter.persistencia.entidad;

import ar.edu.undec.pendingtasks.core.dominio.EstadoInscripcion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inscripciones")
public class InscripcionEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private CursoEntity curso;

    @Column(name = "estudiante_email", nullable = false, length = 255)
    private String estudianteEmail;

    @Column(name = "estudiante_nombre", nullable = false, length = 200)
    private String estudianteNombre;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDateTime fechaInscripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoInscripcion estado;

    @Column(name = "monto_abonado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoAbonado;

    protected InscripcionEntity() {
    }

    public InscripcionEntity(
            UUID id,
            CursoEntity curso,
            String estudianteEmail,
            String estudianteNombre,
            LocalDateTime fechaInscripcion,
            EstadoInscripcion estado,
            BigDecimal montoAbonado
    ) {
        this.id = id;
        this.curso = curso;
        this.estudianteEmail = estudianteEmail;
        this.estudianteNombre = estudianteNombre;
        this.fechaInscripcion = fechaInscripcion;
        this.estado = estado;
        this.montoAbonado = montoAbonado;
    }

    public UUID getId() {
        return id;
    }

    public CursoEntity getCurso() {
        return curso;
    }

    public String getEstudianteEmail() {
        return estudianteEmail;
    }

    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public BigDecimal getMontoAbonado() {
        return montoAbonado;
    }
}
