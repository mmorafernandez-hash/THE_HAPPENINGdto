package es.safareyes.the_happening.dtos.response;

// Datos que devolvemos al listar los lugares o espacios disponibles del centro
public record LugarResponseDTO(
        Long id,
        String nombre,
        Integer aforo
) {}
