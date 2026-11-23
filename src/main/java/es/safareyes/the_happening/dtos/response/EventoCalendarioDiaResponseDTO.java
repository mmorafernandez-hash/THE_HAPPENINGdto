package es.safareyes.the_happening.dtos.response;

import java.time.LocalDate;
import java.util.List;

// Agrupa los eventos de un mismo día para pintar la vista de calendario
public record EventoCalendarioDiaResponseDTO(
        LocalDate fecha,
        List<EventoResumenResponseDTO> eventos
) {}