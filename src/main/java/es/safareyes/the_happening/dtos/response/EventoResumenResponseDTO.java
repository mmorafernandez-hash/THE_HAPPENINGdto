package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;

// Tarjeta resumida de un evento para los listados paginados
public record EventoResumenResponseDTO(
        Long id,
        String titulo,
        LocalDateTime inicio,
        LocalDateTime fin,
        String estado,
        Integer aforoMaximo,
        long inscritosConfirmados,
        String lugarNombre,
        String categoriaNombre,
        String categoriaColor
) {}