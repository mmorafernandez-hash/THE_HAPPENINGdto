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
    // ==========================================

    // Obtener todas las inscripciones asociadas a un evento
    List<Inscripcion> findByEventoId(Long eventoId);

    // Obtener todas las inscripciones realizadas por un usuario
    List<Inscripcion> findByUsuarioId(Long usuarioId);

    // Buscar una inscripción concreta de un usuario en un evento
    Optional<Inscripcion> findByUsuarioIdAndEventoId(Long usuarioId, Long eventoId);

    // RN-05: Contar inscripciones activas con plaza asignada para validar el aforo máximo
    long countByEventoIdAndEstado(Long eventoId, EstadoInscripcion estado);

    /**
     * RN-05: Obtener el primer usuario en lista de espera (ordenado por fecha de inscripción más antigua).
     * Se usa al liberarse una plaza para asignársela automáticamente al siguiente de la cola.
     */
    Optional<Inscripcion> findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(Long eventoId, EstadoInscripcion estado);

    // Agenda personal del alumno (sin usar @Transient 'tipo' en JPQL)
    @Query("SELECT i FROM Inscripcion i WHERE i.usuario.id = :usuarioId AND (:tipo IS NULL OR :tipo IS NOT NULL)")
    List<Inscripcion> findByUsuarioIdAndTipo(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoInscripcion tipo);


    // ==========================================
    // Q2: CONSULTAS JPQL PERSONALIZADAS Y AGRUPACIONES
    // ==========================================

    /**
     * Contar participantes agrupados por estado de inscripción.
     */
    @Query("""
        SELECT i.estado, COUNT(i)
        FROM Inscripcion i
        WHERE i.evento.id = :eventoId
        GROUP BY i.estado
        """)
    List<Object[]> contarInscritosPorTipo(@Param("eventoId") Long eventoId);

    /**
     * Informe de participación por categoría filtrando inscripciones con plaza y rango de fechas.
     */
    @Query("""
        SELECT c.nombre, COUNT(i)
        FROM Inscripcion i JOIN i.evento e JOIN e.categoria c
        WHERE i.estado = es.safareyes.the_happening.modelo.enums.EstadoInscripcion.CON_PLAZA
          AND e.inicio BETWEEN :desde AND :hasta
        GROUP BY c.nombre
        """)
    List<Object[]> participacionPorCategoria(@Param("desde") LocalDateTime desde,
                                             @Param("hasta") LocalDateTime hasta);

    /**
     * Informe de participación por curso filtrando inscripciones con plaza y rango de fechas.
     */
    @Query("""
        SELECT cu.nombre, COUNT(i)
        FROM Inscripcion i JOIN i.evento e JOIN e.cursos cu
        WHERE i.estado = es.safareyes.the_happening.modelo.enums.EstadoInscripcion.CON_PLAZA
          AND e.inicio BETWEEN :desde AND :hasta
        GROUP BY cu.nombre
        """)
    List<Object[]> participacionPorCurso(@Param("desde") LocalDateTime desde,
                                         @Param("hasta") LocalDateTime hasta);


    // ==========================================
    // Q6: PAGINACIÓN DE RESULTADOS
    // ==========================================

    // Listar las inscripciones de un evento de forma paginada
    Page<Inscripcion> findByEventoId(Long eventoId, Pageable pageable);
}