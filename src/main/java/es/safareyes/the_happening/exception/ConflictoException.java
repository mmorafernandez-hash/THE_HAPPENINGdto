package es.safareyes.the_happening.exception;

// Se lanza cuando hay solapamiento de horarios en un lugar o registros duplicados (HTTP 409)
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}