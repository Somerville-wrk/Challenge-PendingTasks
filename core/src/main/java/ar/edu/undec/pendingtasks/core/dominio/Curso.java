package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoCerrableException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoYaFinalizadoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Pattern;

public class Curso {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^CUR-\\d{3}$");

    private final UUID id;
    private final String codigo;
    private final String titulo;
    private final Integer cupoMaximo;
    private final LocalDate fechaInicio;
    private EstadoCurso estado;
    private final BigDecimal arancel;

    private Curso(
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

    public static Curso factory(
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            BigDecimal arancel,
            EstadoCurso estado
    ) {
        EstadoCurso estadoInicial = estado != null ? estado : EstadoCurso.PUBLICADO;
        return reconstituir(
                UUID.randomUUID(),
                codigo,
                titulo,
                cupoMaximo,
                fechaInicio,
                arancel,
                estadoInicial
        );
    }

    public static Curso reconstituir(
            UUID id,
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            BigDecimal arancel,
            EstadoCurso estado
    ) {
        UUID idValidado = validarId(id);
        String codigoValidado = validarCodigo(codigo);
        String tituloValidado = validarTitulo(titulo);
        Integer cupoValidado = validarCupoMaximo(cupoMaximo);
        LocalDate fechaValidada = validarFechaInicio(fechaInicio);
        BigDecimal arancelValidado = validarArancel(arancel);
        EstadoCurso estadoValidado = validarEstado(estado);

        return new Curso(
                idValidado,
                codigoValidado,
                tituloValidado,
                cupoValidado,
                fechaValidada,
                estadoValidado,
                arancelValidado
        );
    }

    private static UUID validarId(UUID id) {
        if (id == null) {
            throw new CursoInvalidoException("El identificador del curso es obligatorio");
        }
        return id;
    }

    private static EstadoCurso validarEstado(EstadoCurso estado) {
        if (estado == null) {
            throw new CursoInvalidoException("El estado del curso es obligatorio");
        }
        return estado;
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo).matches()) {
            throw new CursoInvalidoException("El código del curso debe respetar el formato CUR-001");
        }
        return codigo;
    }

    private static String validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new CursoInvalidoException("El título del curso es obligatorio");
        }
        return titulo.trim();
    }

    private static Integer validarCupoMaximo(Integer cupoMaximo) {
        if (cupoMaximo == null || cupoMaximo <= 0) {
            throw new CursoInvalidoException("El cupo máximo del curso debe ser mayor a cero");
        }
        return cupoMaximo;
    }

    private static LocalDate validarFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new CursoInvalidoException("La fecha de inicio del curso es obligatoria");
        }
        return fechaInicio;
    }

    private static BigDecimal validarArancel(BigDecimal arancel) {
        if (arancel == null || arancel.compareTo(BigDecimal.ZERO) < 0) {
            throw new CursoInvalidoException("El arancel del curso debe ser mayor o igual a cero");
        }
        return arancel;
    }

    public boolean admiteInscripciones() {
        return this.estado == EstadoCurso.PUBLICADO || this.estado == EstadoCurso.EN_CURSO;
    }

    public void validarParaCierreActa() {
        if (this.estado == EstadoCurso.FINALIZADO) {
            throw new CursoYaFinalizadoException(this.id);
        }
        if (this.estado != EstadoCurso.PUBLICADO && this.estado != EstadoCurso.EN_CURSO) {
            throw new CursoNoCerrableException(this.id, this.estado);
        }
    }

    public void finalizar() {
        validarParaCierreActa();
        this.estado = EstadoCurso.FINALIZADO;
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
