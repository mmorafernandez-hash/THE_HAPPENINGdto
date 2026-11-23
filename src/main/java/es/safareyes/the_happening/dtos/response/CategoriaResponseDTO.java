package es.safareyes.the_happening.dtos.response;

// Datos que devolvemos al listar las categorías disponibles
public record CategoriaResponseDTO(
        Long id,
        String nombre,
        String color
) {}