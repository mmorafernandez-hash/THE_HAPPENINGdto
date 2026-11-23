package es.safareyes.the_happening.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

// Datos para publicar los resultados, ganadores o fotos cuando acaba el evento
public record CrearPublicacionRequestDTO(

        @NotBlank(message = "El texto de la publicación es obligatorio")
        @Size(max = 2000, message = "El contenido no puede superar los 2000 caracteres")
        String contenido,

        List<String> urlsFotos // Lista opcional con las URLs de las fotos
) {}