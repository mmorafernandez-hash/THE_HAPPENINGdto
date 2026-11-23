package es.safareyes.the_happening.repositorios;

import es.safareyes.the_happening.modelo.Notificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {

    // ==========================================
    // Q1: CONSULTAS DERIVADAS
    // ==========================================

    // Buscar notificaciones pertenecientes a un usuario destinatario
    List<Notificacion> findByDestinatarioId(Long destinatarioId);

    // Contar notificaciones no leídas de un usuario (para mostrar la campanita con contador)
    long countByDestinatarioIdAndLeidaFalse(Long destinatarioId);

    // ==========================================
    // Q6: PAGINACIÓN DE NOTIFICACIONES
    // ==========================================

    // Obtener notificaciones de un usuario filtrando por si están leídas o no (paginado)
    Page<Notificacion> findByDestinatarioIdAndLeida(Long destinatarioId, Boolean leida, Pageable pageable);

    // Obtener todas las notificaciones de un usuario ordenadas por fecha de creación descendente (paginado)
    Page<Notificacion> findByDestinatarioIdOrderByFechaCreacionDesc(Long destinatarioId, Pageable pageable);
}