package es.safareyes.the_happening.dtos.response;

import java.util.List;

// Envoltorio genérico para devolver listados paginados limpios al frontend
public record PaginaResponseDTO<T>(
        List<T> contenido,
        int paginaActual,
        int tamanoPagina,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {}