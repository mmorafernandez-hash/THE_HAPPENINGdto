package es.safareyes.the_happening.exception;

// Se lanza cuando la petición es válida en forma pero viola una regla de negocio (HTTP 422)
// Por ejemplo: inscribirse fuera de plazo, publicar en evento no finalizado o transición de estado inválida
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}