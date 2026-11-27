package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;

/**
 * Proyección de interfaz para leer el número de inscripciones agrupadas por estado.
 * Coincide con los alias estado y total de la consulta JPQL.
 */
public interface ConteoEstadoInscripcionProjection {
    EstadoInscripcion getEstado();
    Long getTotal();
}