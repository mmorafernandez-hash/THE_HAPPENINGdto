package es.safareyes.the_happening.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail crearProblema(HttpStatus estado, String titulo, String detalle, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(estado, detalle);
        problem.setTitle(titulo);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", LocalDateTime.now());
        return problem;
    }

    // 400 Bad Request - Errores de validación @Valid en los DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = crearProblema(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Uno o más campos de la petición no son válidos",
                request
        );

        Map<String, String> erroresCampos = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.put(error.getField(), error.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors().forEach(error ->
                erroresCampos.put(error.getObjectName(), error.getDefaultMessage())
        );

        problem.setProperty("errores", erroresCampos);
        return problem;
    }

    // 403 Forbidden - Permisos insuficientes o recurso ajeno
    @ExceptionHandler(AccesoDenegadoException.class)
    public ProblemDetail manejarAccesoDenegado(AccesoDenegadoException ex, HttpServletRequest request) {
        return crearProblema(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                ex.getMessage(),
                request
        );
    }

    // 404 Not Found - Recurso no encontrado
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return crearProblema(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                ex.getMessage(),
                request
        );
    }

    // 409 Conflict - Solapamientos o duplicados
    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail manejarConflicto(ConflictoException ex, HttpServletRequest request) {
        return crearProblema(
                HttpStatus.CONFLICT,
                "Conflicto de datos",
                ex.getMessage(),
                request
        );
    }

    // 413 Content Too Large - Fichero mayor al máximo permitido (5 MB)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail manejarTamanoFichero(HttpServletRequest request) {
        return crearProblema(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Fichero demasiado grande",
                "El archivo supera el tamaño máximo permitido de 5 MB",
                request
        );
    }

    // 422 Unprocessable Entity - Violación de regla de negocio
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return crearProblema(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Regla de negocio incumplida",
                ex.getMessage(),
                request
        );
    }

    // 500 Internal Server Error - Cualquier otro error no controlado
    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarErrorGeneral(Exception ex, HttpServletRequest request) {
        return crearProblema(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                "Ha ocurrido un error inesperado: " + ex.getMessage(),
                request
        );
    }
}