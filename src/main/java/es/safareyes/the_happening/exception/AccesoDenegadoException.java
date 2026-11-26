package es.safareyes.the_happening.exception;

// Se lanza cuando un usuario intenta acceder, modificar o inscribirse en algo sin permiso (HTTP 403)
// Por ejemplo: inscribirse en un evento de otro curso o editar un evento ajeno
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}