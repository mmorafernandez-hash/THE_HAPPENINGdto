package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;
import java.util.List;

// Datos de la publicación con resultados, ganadores o fotos al terminar un evento
public record PublicacionResponseDTO(
        Long id,
        Long eventoId,
        String contenido,
        LocalDateTime fechaPublicacion,
        String autorNombre,
        List<String> urlsFotos
) {}