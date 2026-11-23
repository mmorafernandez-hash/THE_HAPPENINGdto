package es.safareyes.the_happening.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Sirve para publicar o cancelar un evento
public record CambioEstadoEventoRequestDTO(

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PUBLICADO|CANCELADO", message = "Solo se permite PUBLICADO o CANCELADO")
        String estado
) {}