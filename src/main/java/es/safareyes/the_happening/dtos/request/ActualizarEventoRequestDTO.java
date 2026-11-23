package es.safareyes.the_happening.dtos.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

// Datos para editar un evento existente todos los campos son opcionales
public record ActualizarEventoRequestDTO(

        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        String descripcion,

        String requisitos,

        LocalDateTime inicio,

        LocalDateTime fin,

        LocalDateTime fechaLimiteInscripcion,

        @Positive(message = "El aforo debe ser mayor que 0")
        Integer aforoMaximo,

        Long lugarId,

        Long categoriaId,

        Set<Long> cursoIds
) {}