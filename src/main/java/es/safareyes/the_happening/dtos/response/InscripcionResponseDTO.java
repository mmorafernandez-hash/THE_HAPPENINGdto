package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;

// Datos de la inscripción de un alumno en un evento
public record InscripcionResponseDTO(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        String usuarioEmail,
        Long eventoId,
        String eventoTitulo,
        String tipo,
        Boolean asistido,
        LocalDateTime fechaInscripcion
) {}