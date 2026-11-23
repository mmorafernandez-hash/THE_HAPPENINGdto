package es.safareyes.the_happening.dtos.request;

import jakarta.validation.constraints.NotNull;

// Sirve para que el organizador pase lista y marque si el alumno ha asistido o no
public record AsistenciaRequestDTO(

        @NotNull(message = "Debes indicar si ha asistido o no (true/false)")
        Boolean asistido
) {}