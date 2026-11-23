package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;
import java.util.Map;

// Formato estándar para devolver errores claros al frontend o Postman
public record ErrorResponseDTO(
        LocalDateTime fechaHora,
        int codigoEstado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> erroresValidacion
) {}