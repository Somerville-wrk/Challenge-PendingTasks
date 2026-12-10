package ar.edu.undec.pendingtasks.adapter.web.excepcion;

import ar.edu.undec.pendingtasks.adapter.web.dto.ErrorResponse;
import ar.edu.undec.pendingtasks.core.excepcion.CursoDuplicadoException;
import ar.edu.undec.pendingtasks.core.excepcion.CursoInvalidoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
