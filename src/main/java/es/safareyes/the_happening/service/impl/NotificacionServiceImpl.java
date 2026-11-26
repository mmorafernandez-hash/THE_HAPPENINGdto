package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.response.NotificacionResponseDTO;
import es.safareyes.the_happening.modelo.Notificacion;
import es.safareyes.the_happening.repositorios.INotificacionRepository;
import es.safareyes.the_happening.service.NotificacionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {

    private final INotificacionRepository notificacionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<NotificacionResponseDTO> listarPorUsuario(Long usuarioId, Boolean leida, Pageable pageable) {
        Page<Notificacion> pagina = (leida != null)
                ? notificacionRepository.findByDestinatarioIdAndLeida(usuarioId, leida, pageable)
                : notificacionRepository.findByDestinatarioIdOrderByCreadaEnDesc(usuarioId, pageable);

        return pagina.map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarNoLeidas(Long usuarioId) {
        return notificacionRepository.countByDestinatarioIdAndLeidaFalse(usuarioId);
    }

    @Override
    @Transactional
    public NotificacionResponseDTO marcarComoLeida(Long notificacionId, Long usuarioId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new EntityNotFoundException("Notificación no encontrada con ID: " + notificacionId));

        if (!notificacion.getDestinatario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("No tienes permiso para modificar esta notificación.");
        }

        notificacion.setLeida(true);
        return toDTO(notificacionRepository.save(notificacion));
    }

    private NotificacionResponseDTO toDTO(Notificacion n) {
        return new NotificacionResponseDTO(
                n.getId(),
                n.getTipo(),
                n.getMensaje(),
                n.getRecurso(),
                n.getRecursoId(),
                n.getLeida(),
                n.getCreadaEn()
        );
    }
}