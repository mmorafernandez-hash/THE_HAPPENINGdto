package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Inscripcion;
import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.modelo.enums.TipoInscripcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IInscripcionRepository extends JpaRepository<Inscripcion, Long> {

    // ==========================================
    // Q1: CONSULTAS DERIVADAS (SPRING DATA JPA)
    // Spring genera el SQL automáticamente a partir del nombre del método
    // ==========================================

    // Devuelve todas las inscripciones de un evento concreto
    List<Inscripcion> findByEventoId(Long eventoId);

    // Devuelve todas las inscripciones realizadas por un usuario
    List<Inscripcion> findByUsuarioId(Long usuarioId);

    // Busca la inscripción de un usuario específico en un evento específico (puede no existir -> Optional)
    Optional<Inscripcion> findByUsuarioIdAndEventoId(Long usuarioId, Long eventoId);

    // RN-05: Cuenta cuántas inscripciones tiene un evento en un estado concreto (p. ej. CON_PLAZA) para controlar el aforo
    long countByEventoIdAndEstado(Long eventoId, EstadoInscripcion estado);

    /**
     * RN-05: Busca la inscripción más antigua en un estado dado (p. ej. LISTA_ESPERA) para un evento.
     * 'First' limita a 1 resultado y 'OrderByFechaInscripcionAsc' aplica orden FIFO (primero en entrar, primero en salir).
     */
    Optional<Inscripcion> findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(Long eventoId, EstadoInscripcion estado);

    // Consulta JPQL de ejemplo para agenda personal del usuario; el campo 'tipo' es @Transient en la entidad, por eso no se filtra por columna
    @Query("SELECT i FROM Inscripcion i WHERE i.usuario.id = :usuarioId AND (:tipo IS NULL OR :tipo IS NOT NULL)")
    List<Inscripcion> findByUsuarioIdAndTipo(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoInscripcion tipo);


    // ==========================================
    // Q2: CONSULTAS JPQL PERSONALIZADAS Y AGRUPACIONES
    // Usan alias ('AS ...') para enlazar cada columna con los getters de la proyección
    // ==========================================

    /**
     * Agrupa las inscripciones de un evento por EstadoInscripcion y cuenta cuántas hay en cada estado.
     * 'estado' -> getEstado(), 'total' -> getTotal().
     */
    @Query("""
        SELECT i.estado AS estado, COUNT(i) AS total
        FROM Inscripcion i
        WHERE i.evento.id = :eventoId
        GROUP BY i.estado
        """)
    List<ConteoEstadoInscripcionProjection> contarInscritosPorTipo(@Param("eventoId") Long eventoId);

    /**
     * Calcula inscripciones CON_PLAZA agrupadas por categoría dentro de un rango de fechas de inicio del evento.
     * Une Inscripcion -> Evento -> Categoria; 'categoria' -> getCategoria(), 'total' -> getTotal().
     */
    @Query("""
        SELECT c.nombre AS categoria, COUNT(i) AS total
        FROM Inscripcion i JOIN i.evento e JOIN e.categoria c
        WHERE i.estado = es.safareyes.the_happening.modelo.enums.EstadoInscripcion.CON_PLAZA
          AND e.inicio BETWEEN :desde AND :hasta
        GROUP BY c.nombre
        """)
    List<ParticipacionCategoriaProjection> participacionPorCategoria(@Param("desde") LocalDateTime desde,
                                                                     @Param("hasta") LocalDateTime hasta);

    /**
     * Calcula inscripciones CON_PLAZA agrupadas por curso asociado al evento dentro de un rango de fechas.
     * Une Inscripcion -> Evento -> cursos (relación muchos a muchos); 'curso' -> getCurso(), 'total' -> getTotal().
     */
    @Query("""
        SELECT cu.nombre AS curso, COUNT(i) AS total
        FROM Inscripcion i JOIN i.evento e JOIN e.cursos cu
        WHERE i.estado = es.safareyes.the_happening.modelo.enums.EstadoInscripcion.CON_PLAZA
          AND e.inicio BETWEEN :desde AND :hasta
        GROUP BY cu.nombre
        """)
    List<ParticipacionCursoProjection> participacionPorCurso(@Param("desde") LocalDateTime desde,
                                                             @Param("hasta") LocalDateTime hasta);


    // ==========================================
    // Q6: PAGINACIÓN DE RESULTADOS
    // ==========================================

    // Devuelve las inscripciones de un evento divididas en páginas según el objeto Pageable
    Page<Inscripcion> findByEventoId(Long eventoId, Pageable pageable);
}