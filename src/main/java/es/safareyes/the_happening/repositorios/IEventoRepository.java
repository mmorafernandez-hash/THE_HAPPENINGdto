package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Curso;
import es.safareyes.the_happening.modelo.Evento;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@SuppressWarnings({"SqlResolve", "SqlNoDataSourceInspection"})
public interface IEventoRepository extends JpaRepository<Evento, Long>, JpaSpecificationExecutor<Evento> {

    // ==========================================
    // Q1: CONSULTAS DERIVADAS (SPRING DATA JPA)
    // ==========================================

    // Buscar eventos por la ID de la categoría asociada
    List<Evento> findByCategoriaId(Long categoriaId);

    // Buscar eventos por la ID del lugar donde se celebran
    List<Evento> findByLugarId(Long lugarId);

    // Buscar eventos por su estado enum (PUBLICADO, BORRADOR, etc.)
    List<Evento> findByEstado(EstadoEvento estado);

    // Búsqueda por coincidencia de texto en el título (case insensitive)
    List<Evento> findByTituloContainingIgnoreCase(String texto);

    // Búsqueda de eventos por rango de fechas de inicio ordenados de forma ascendente
    List<Evento> findByInicioBetweenOrderByInicioAsc(LocalDateTime desde, LocalDateTime hasta);

    // Buscar eventos creados por un usuario organizador específico
    List<Evento> findByOrganizadorId(Long usuarioId);

    // Q1 Combinado: Obtener eventos por estado dentro de un rango de fechas para el calendario
    List<Evento> findByEstadoAndInicioBetweenOrderByInicioAsc(EstadoEvento estado, LocalDateTime desde, LocalDateTime hasta);


    // ==========================================
    // Q2: CONSULTAS JPQL PERSONALIZADAS
    // ==========================================

    /**
     - RN-01: Comprueba si existe solapamiento de horarios en un lugar.
     - Retorna true si hay algún evento activo (no cancelado) que se solape con el intervalo dado.
     - Soporta creación (:id IS NULL) y edición (:id != e.id).
     */
    @Query("SELECT COUNT(e) > 0 FROM Evento e WHERE e.lugar.id = :lugarId " +
            "AND e.estado <> es.safareyes.the_happening.modelo.enums.EstadoEvento.CANCELADO " +
            "AND (:id IS NULL OR e.id <> :id) " +
            "AND (e.inicio < :fin AND e.fin > :inicio)")
    boolean existeSolapamientoLugar(@Param("lugarId") Long lugarId,
                                    @Param("inicio") LocalDateTime inicio,
                                    @Param("fin") LocalDateTime fin,
                                    @Param("id") Long id);

    /**
     - RN-03: Eventos visibles para un curso específico o abiertos a todos los cursos (lista vacía).
     */
    @Query("SELECT DISTINCT e FROM Evento e LEFT JOIN e.cursos c " +
            "WHERE e.estado = :estado AND (c.id = :cursoId OR SIZE(e.cursos) = 0)")
    List<Evento> findVisiblesParaCurso(@Param("estado") EstadoEvento estado, @Param("cursoId") Long cursoId);

    // Comprobación JPQL de pertenencia de curso usando el operador MEMBER OF
    @Query("SELECT e FROM Evento e WHERE :curso MEMBER OF e.cursos AND e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.PUBLICADO")
    List<Evento> findVisiblesParaCursoMemberOf(@Param("curso") Curso curso);


    // ==========================================
    // Q3: CONSULTAS SQL NATIVAS
    // ==========================================

    // Informe nativo: Conteo de eventos agrupados por fecha de inicio
    @Query(value = """
        SELECT DATE(e.fecha_inicio) AS dia, COUNT(*) AS total
        FROM evento e
        WHERE e.fecha_inicio >= :desde AND e.fecha_inicio < :hasta
        GROUP BY DATE(e.fecha_inicio)
        ORDER BY dia
        """, nativeQuery = true)
    List<Object[]> eventosPorDia(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // Informe nativo: Total de asistentes por categoría de evento en inscripciones confirmadas
    @Query(value = """
        SELECT c.nombre AS categoria, COUNT(i.id) AS total
        FROM inscripcion i
        JOIN evento e ON e.id = i.evento_id
        JOIN categoria c ON c.id = e.categoria_id
        WHERE i.estado IN ('CON_PLAZA', 'CONFIRMADA')
        GROUP BY c.nombre
        """, nativeQuery = true)
    List<Object[]> participacionNativaPorCategoria();


    // ==========================================
    // Q4: MODIFICACIÓN MASIVA EN LOTE (@Modifying)
    // ==========================================

    /**
     - Tarea programada / Scheduler: Marca como FINALIZADO los eventos cuya fecha fin ya haya pasado.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Evento e SET e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.FINALIZADO " +
            "WHERE e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.PUBLICADO AND e.fin < :ahora")
    int finalizarEventosTerminados(@Param("ahora") LocalDateTime ahora);


    // ==========================================
    // Q6 & Q7: PAGINACIÓN Y BÚSQUEDAS DINÁMICAS
    // ==========================================

    // Listar eventos por estado de forma paginada
    Page<Evento> findByEstado(EstadoEvento estado, Pageable pageable);

    // Listar eventos por categoría de forma paginada
    Page<Evento> findByCategoriaId(Long categoriaId, Pageable pageable);

    // Q7: Búsquedas con Specification (Heredado directamente de JpaSpecificationExecutor)
    @Override
    Page<Evento> findAll(Specification<Evento> spec, Pageable pageable);


    // ==========================================
    // Q8: OPTIMIZACIÓN DE CARGA (@EntityGraph / Evitar N+1)
    // ==========================================

    /**
     - Carga en un solo JOIN el evento junto con su Lugar, Categoría y la lista de Cursos asociados.
     */
    @EntityGraph(attributePaths = {"lugar", "categoria", "cursos"})
    Optional<Evento> findWithDetallesById(Long id);

    /**
     - Carga el evento junto con sus Publicaciones asociadas.
     */
    @EntityGraph(attributePaths = {"publicaciones"})
    Optional<Evento> findConPublicacionesById(Long id);
}