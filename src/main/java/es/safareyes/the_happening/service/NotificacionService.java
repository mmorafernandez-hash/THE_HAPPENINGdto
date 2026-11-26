package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.response.NotificacionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificacionService {

    Page<NotificacionResponseDTO> listarPorUsuario(Long usuarioId, Boolean leida, Pageable pageable);

    long contarNoLeidas(Long usuarioId);

    NotificacionResponseDTO marcarComoLeida(Long notificacionId, Long usuarioId);
}