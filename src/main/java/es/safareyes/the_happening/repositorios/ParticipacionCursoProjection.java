package es.safareyes.the_happening.repositorios;

/**
 * Proyección de interfaz para leer la participación agrupada por nombre de curso.
 * Coincide con los alias curso y total de la consulta JPQL.
 */
public interface ParticipacionCursoProjection {
    String getCurso();
    Long getTotal();
}