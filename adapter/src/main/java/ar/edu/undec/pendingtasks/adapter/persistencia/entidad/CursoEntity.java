package ar.edu.undec.pendingtasks.adapter.persistencia.entidad;

import ar.edu.undec.pendingtasks.core.dominio.EstadoCurso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "cursos")
public class CursoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "cupo_maximo", nullable = false)
    private Integer cupoMaximo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCurso estado;

    @Column(name = "arancel", nullable = false, precision = 12, scale = 2)
    private BigDecimal arancel;

    protected CursoEntity() {
    }

    public CursoEntity(
            UUID id,
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            EstadoCurso estado,
            BigDecimal arancel
    ) {
        this.id = id;
        this.codigo = codigo;
        this.titulo = titulo;
        this.cupoMaximo = cupoMaximo;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.arancel = arancel;
    }

    public UUID getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getCupoMaximo() {
        return cupoMaximo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoCurso getEstado() {
        return estado;
    }

    public BigDecimal getArancel() {
        return arancel;
    }
}
