package es.safareyes.the_happening.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Sirve para que un alumno se apunte con me interesa o asistire
public record InscripcionRequestDTO(

        @NotBlank(message = "El tipo de inscripción es obligatorio")
        @Pattern(regexp = "ME_INTERESA|ASISTIRE", message = "Solo se permite ME_INTERESA o ASISTIRE")
        String tipo
) {}