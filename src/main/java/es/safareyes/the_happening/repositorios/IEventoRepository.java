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

    // --- Derived queries (consultas generadas automáticamente por Spring Data según el nombre del método) ---

    // Filtra eventos por el ID de su categoría (navega por la relación Evento -> categoria.id)
    List<Evento> findByCategoriaId(Long categoriaId);

    // Filtra eventos por el ID del lugar donde se celebran
    List<Evento> findByLugarId(Long lugarId);

    // Filtra eventos según el valor del enum EstadoEvento (BORRADOR, PUBLICADO, CANCELADO, FINALIZADO)
    List<Evento> findByEstado(EstadoEvento estado);

    // Busca eventos cuyo título contenga el texto indicado, ignorando mayúsculas/minúsculas (LIKE %texto%)
    List<Evento> findByTituloContainingIgnoreCase(String texto);

    // Busca eventos cuya fecha de inicio esté entre 'desde' y 'hasta', ordenados de más antiguo a más reciente
    List<Evento> findByInicioBetweenOrderByInicioAsc(LocalDateTime desde, LocalDateTime hasta);

    // Obtiene todos los eventos creados por un organizador concreto
    List<Evento> findByOrganizadorId(Long usuarioId);

    // Combina filtro por estado + rango de fechas de inicio, ordenado ascendentemente por inicio
    List<Evento> findByEstadoAndInicioBetweenOrderByInicioAsc(EstadoEvento estado, LocalDateTime desde, LocalDateTime hasta);


    // ==========================================
    // Q2: CONSULTAS JPQL PERSONALIZADAS
    // (Trabajan sobre entidades y atributos Java, no sobre nombres de tablas/columnas SQL)
    // ==========================================

    /**
     * RN-01 (Regla de negocio): Comprueba si ya existe un evento no cancelado en el mismo lugar
     * que se solape en horario con [inicio, fin).
     * - Si 'id' es null (creación), no excluye ningún evento.
     * - Si 'id' no es null (edición), excluye el propio evento (e.id <> :id) para no solaparse consigo mismo.
     * - Dos intervalos [A_ini, A_fin) y [B_ini, B_fin) se solapan si A_ini < B_fin y A_fin > B_ini.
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
     * RN-03: Devuelve eventos en un estado dado que sean visibles para un curso concreto
     * o que no tengan cursos asignados (SIZE(e.cursos) = 0 -> abiertos a todos los cursos).
     * DISTINCT evita duplicados cuando se hace LEFT JOIN con la colección cursos.
     */
    @Query("SELECT DISTINCT e FROM Evento e LEFT JOIN e.cursos c " +
            "WHERE e.estado = :estado AND (c.id = :cursoId OR SIZE(e.cursos) = 0)")
    List<Evento> findVisiblesParaCurso(@Param("estado") EstadoEvento estado, @Param("cursoId") Long cursoId);

    // Misma idea de visibilidad por curso usando el operador JPQL MEMBER OF sobre la colección 'cursos'
    @Query("SELECT e FROM Evento e WHERE :curso MEMBER OF e.cursos AND e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.PUBLICADO")
    List<Evento> findVisiblesParaCursoMemberOf(@Param("curso") Curso curso);


    // ==========================================
    // Q3: CONSULTAS SQL NATIVAS CON PROYECCIONES
    // (nativeQuery = true -> SQL real de la BD; usamos interfaces de proyección en vez de Object[])
    // ==========================================

    // Agrupa los eventos de un rango de fechas por día (DATE(e.fecha_inicio)) y cuenta cuántos hay cada día.
    // Los alias 'dia' y 'total' mapean con getDia() y getTotal() de EventoPorDiaProjection.
    @Query(value = """
        SELECT DATE(e.fecha_inicio) AS dia, COUNT(*) AS total
        FROM evento e
        WHERE e.fecha_inicio >= :desde AND e.fecha_inicio < :hasta
        GROUP BY DATE(e.fecha_inicio)
        ORDER BY dia
        """, nativeQuery = true)
    List<EventoPorDiaProjection> eventosPorDia(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // Cuenta inscripciones confirmadas o con plaza agrupadas por nombre de categoría uniendo inscripcion, evento y categoria.
    // Los alias 'categoria' y 'total' mapean con getCategoria() y getTotal() de ParticipacionCategoriaProjection.
    @Query(value = """
        SELECT c.nombre AS categoria, COUNT(i.id) AS total
        FROM inscripcion i
        JOIN evento e ON e.id = i.evento_id
        JOIN categoria c ON c.id = e.categoria_id
        WHERE i.estado IN ('CON_PLAZA', 'CONFIRMADA')
        GROUP BY c.nombre
        """, nativeQuery = true)
    List<ParticipacionCategoriaProjection> participacionNativaPorCategoria();


    // ==========================================
    // Q4: MODIFICACIÓN MASIVA EN LOTE (@Modifying)
    // ==========================================

    /**
     * Actualiza directamente en BD a FINALIZADO los eventos PUBLICADOS cuya fecha fin ya pasó (< :ahora).
     * - @Modifying indica que es una consulta de escritura (UPDATE/DELETE), no un SELECT.
     * - clearAutomatically = true limpia el contexto de persistencia para evitar datos desfasados en memoria.
     * - Devuelve el número de filas afectadas.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Evento e SET e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.FINALIZADO " +
            "WHERE e.estado = es.safareyes.the_happening.modelo.enums.EstadoEvento.PUBLICADO AND e.fin < :ahora")
    int finalizarEventosTerminados(@Param("ahora") LocalDateTime ahora);


    // ==========================================
    // Q6 & Q7: PAGINACIÓN Y BÚSQUEDAS DINÁMICAS
    // ==========================================

    // Versión paginada de buscar por estado (recibe Pageable: página, tamaño y orden)
    Page<Evento> findByEstado(EstadoEvento estado, Pageable pageable);

    // Versión paginada de buscar por categoría
    Page<Evento> findByCategoriaId(Long categoriaId, Pageable pageable);

    // Permite construir filtros opcionales dinámicos en el servicio usando Specification + paginación
    @Override
    Page<Evento> findAll(Specification<Evento> spec, Pageable pageable);


    // ==========================================
    // Q8: OPTIMIZACIÓN DE CARGA (@EntityGraph / Evitar N+1)
    // ==========================================

    /**
     * Fuerza a cargar en una consulta 'lugar', 'categoria' y 'cursos' junto al evento para evitar
     * consultas extra (N+1) o LazyInitializationException al acceder a ellos fuera de sesión.
     */
    @EntityGraph(attributePaths = {"lugar", "categoria", "cursos"})
    Optional<Evento> findWithDetallesById(Long id);

    /**
     * Carga el evento junto con sus 'publicaciones' asociadas en una sola operación.
     */
    @EntityGraph(attributePaths = {"publicaciones"})
    Optional<Evento> findConPublicacionesById(Long id);
}