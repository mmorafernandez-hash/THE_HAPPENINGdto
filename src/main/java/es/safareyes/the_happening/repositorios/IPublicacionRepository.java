package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Publicacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPublicacionRepository extends JpaRepository<Publicacion, Long> {

    // ==========================================
    // Q1 & Q8: CONSULTAS CON OPTIMIZACIÓN N+1
    // ==========================================

    /**
     * Endpoint 15: GET /eventos/{id}/publicaciones
     * Carga en una sola consulta SQL las publicaciones de un evento junto con su autor,
     * ordenadas cronológicamente de la más reciente a la más antigua.
     */
    @EntityGraph(attributePaths = {"autor"})
    List<Publicacion> findByEventoIdOrderByFechaCreacionDesc(Long eventoId);

    // Búsqueda básica de publicaciones por ID de evento
    List<Publicacion> findByEventoId(Long eventoId);
}