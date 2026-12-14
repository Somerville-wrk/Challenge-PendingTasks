package ar.edu.undec.pendingtasks.adapter.web.excepcion;

import ar.edu.undec.pendingtasks.adapter.web.dto.ErrorResponse;
import ar.edu.undec.pendingtasks.core.excepcion.CierreActaYaEnProcesoException;
import ar.edu.undec.pendingtasks.core.excepcion.CupoAgotadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoDuplicadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoCerrableException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoEncontradoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoNoInscribibleException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoYaFinalizadoException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionDuplicadaException;
import ar.edu.undec.pendingtasks.core.excepcion.InscripcionInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaInvalidaException;
import ar.edu.undec.pendingtasks.core.excepcion.TareaNoEncontradaException;
import ar.edu.undec.pendingtasks.core.excepcion.TransicionTareaInvalidaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CursoInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarCursoInvalido(
            CursoInvalidoException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(CursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarCursoDuplicado(
            CursoDuplicadoException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.CONFLICT, excepcion.getMessage(), request);
    }

    @ExceptionHandler(InscripcionInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarInscripcionInvalida(
            InscripcionInvalidaException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(CursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarCursoNoEncontrado(
            CursoNoEncontradoException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.NOT_FOUND, excepcion.getMessage(), request);
    }

    @ExceptionHandler({
            CursoNoInscribibleException.class,
            InscripcionDuplicadaException.class,
            CupoAgotadoException.class
    })
    public ResponseEntity<ErrorResponse> manejarConflictosDeInscripcion(
            RuntimeException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.CONFLICT, excepcion.getMessage(), request);
    }

    @ExceptionHandler(TareaInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarTareaInvalida(
            TareaInvalidaException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request);
    }

    @ExceptionHandler(TareaNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> manejarTareaNoEncontrada(
            TareaNoEncontradaException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.NOT_FOUND, excepcion.getMessage(), request);
    }

    @ExceptionHandler({
            CursoYaFinalizadoException.class,
            CursoNoCerrableException.class,
            CierreActaYaEnProcesoException.class,
            TransicionTareaInvalidaException.class
    })
    public ResponseEntity<ErrorResponse> manejarConflictosDeTarea(
            RuntimeException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.CONFLICT, excepcion.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> manejarTipoDeParametroInvalido(
            MethodArgumentTypeMismatchException excepcion,
            HttpServletRequest request
    ) {
        String mensaje = "El parámetro '" + excepcion.getName() + "' tiene un formato inválido";
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionDeArgumentos(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest request
    ) {
        String mensaje = excepcion.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarCuerpoIlegible(
            HttpMessageNotReadableException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud es inválido o contiene valores no reconocidos",
                request
        );
    }

    private ResponseEntity<ErrorResponse> construirRespuesta(
            HttpStatus status,
            String mensaje,
            HttpServletRequest request
    ) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(error);
    }
}
