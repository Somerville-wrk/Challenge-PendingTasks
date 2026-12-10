package ar.edu.undec.pendingtasks.core.dominio;

import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public class Inscripcion {

    private static final Pattern PATRON_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UUID id;
    private final Curso curso;
    private final String estudianteEmail;
    private final String estudianteNombre;
    private final LocalDateTime fechaInscripcion;
    private EstadoInscripcion estado;
    private final BigDecimal montoAbonado;

    private Inscripcion(
            UUID id,
            Curso curso,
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

    public static Inscripcion factory(
            Curso curso,
            String estudianteEmail,
            String estudianteNombre,
            BigDecimal montoAbonado
    ) {
        Curso cursoValidado = validarCurso(curso);
        BigDecimal montoValidado = validarMontoAbonado(montoAbonado, cursoValidado);
        EstadoInscripcion estadoInicial = montoValidado.compareTo(cursoValidado.getArancel()) == 0
                ? EstadoInscripcion.CONFIRMADA
                : EstadoInscripcion.PENDIENTE_PAGO;

        return reconstituir(
                UUID.randomUUID(),
                cursoValidado,
                estudianteEmail,
                estudianteNombre,
                LocalDateTime.now(),
                estadoInicial,
                montoValidado
        );
    }

    public static Inscripcion reconstituir(
            UUID id,
            Curso curso,
            String estudianteEmail,
            String estudianteNombre,
            LocalDateTime fechaInscripcion,
            EstadoInscripcion estado,
            BigDecimal montoAbonado
    ) {
        UUID idValidado = validarId(id);
        Curso cursoValidado = validarCurso(curso);
        String emailValidado = validarEmail(estudianteEmail);
        String nombreValidado = validarNombre(estudianteNombre);
        LocalDateTime fechaValidada = validarFechaInscripcion(fechaInscripcion);
        EstadoInscripcion estadoValidado = validarEstado(estado);
        BigDecimal montoValidado = validarMontoAbonado(montoAbonado, cursoValidado);

        return new Inscripcion(
                idValidado,
                cursoValidado,
                emailValidado,
                nombreValidado,
                fechaValidada,
                estadoValidado,
                montoValidado
        );
    }

    private static UUID validarId(UUID id) {
        if (id == null) {
            throw new InscripcionInvalidaException("El identificador de la inscripción es obligatorio");
        }
        return id;
    }

    private static Curso validarCurso(Curso curso) {
        if (curso == null) {
            throw new InscripcionInvalidaException("El curso de la inscripción es obligatorio");
        }
        return curso;
    }

    private static String validarEmail(String email) {
        if (email == null) {
            throw new InscripcionInvalidaException("El email del estudiante es obligatorio");
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (!PATRON_EMAIL.matcher(emailNormalizado).matches()) {
            throw new InscripcionInvalidaException("El email del estudiante no tiene un formato válido");
        }
        return emailNormalizado;
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new InscripcionInvalidaException("El nombre del estudiante es obligatorio");
        }
        return nombre.trim();
    }

    private static LocalDateTime validarFechaInscripcion(LocalDateTime fechaInscripcion) {
        if (fechaInscripcion == null) {
            throw new InscripcionInvalidaException("La fecha de inscripción es obligatoria");
        }
        return fechaInscripcion;
    }

    private static EstadoInscripcion validarEstado(EstadoInscripcion estado) {
        if (estado == null) {
            throw new InscripcionInvalidaException("El estado de la inscripción es obligatorio");
        }
        return estado;
    }

    private static BigDecimal validarMontoAbonado(BigDecimal montoAbonado, Curso curso) {
        if (montoAbonado == null || montoAbonado.compareTo(BigDecimal.ZERO) < 0) {
            throw new InscripcionInvalidaException("El monto abonado debe ser mayor o igual a cero");
        }
        if (montoAbonado.compareTo(curso.getArancel()) > 0) {
            throw new InscripcionInvalidaException("El monto abonado no puede superar el arancel del curso");
        }
        return montoAbonado;
    }

    public UUID getId() {
        return id;
    }

    public Curso getCurso() {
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
