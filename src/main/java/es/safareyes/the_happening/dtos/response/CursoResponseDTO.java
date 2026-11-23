package es.safareyes.the_happening.dtos.response;

// Datos básicos de un curso para mostrar qué grupos pueden apuntarse a un evento
public record CursoResponseDTO(
        Long id,
        String nombre,
        String nivel
) {}
