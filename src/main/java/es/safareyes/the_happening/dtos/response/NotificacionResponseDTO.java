package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;

public record NotificacionResponseDTO(
        Long id,
        String tipo,
        String mensaje,
        String recurso,
        Long recursoId,
        Boolean leida,
        LocalDateTime creadaEn
) {}