package es.safareyes.the_happening.exception;

// Se lanza cuando no existe un recurso en base de datos (HTTP 404)
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
