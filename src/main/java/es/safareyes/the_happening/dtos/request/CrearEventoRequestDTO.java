package es.safareyes.the_happening.dtos.request;

import es.safareyes.the_happening.dtos.request.validation.FechasEventoValidas;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Set;

// Datos que recibimos cuando alguien crea un evento nuevo
@FechasEventoValidas
public record CrearEventoRequestDTO(

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        String requisitos,

        @NotNull(message = "La fecha de inicio es obligatoria")
        @Future(message = "El evento debe empezar en el futuro")
        LocalDateTime inicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDateTime fin,

        LocalDateTime fechaLimiteInscripcion,

        @Positive(message = "El aforo debe ser mayor que 0")
        Integer aforoMaximo,

        @NotNull(message = "Debes indicar el lugar")
        Long lugarId,

        @NotNull(message = "Debes indicar la categoría")
        Long categoriaId,

        Set<Long> cursoIds
) {}