package es.safareyes.the_happening.dtos.response;

import java.time.LocalDateTime;
import java.util.List;

// Toda la información completa de un evento al abrir su ficha
public record EventoDetalleResponseDTO(
        Long id,
        String titulo,
        String descripcion,
        String requisitos,
        LocalDateTime inicio,
        LocalDateTime fin,
        LocalDateTime fechaLimiteInscripcion,
        String estado,
        Integer aforoMaximo,
        long inscritosConfirmados,
        long interesados,
        LugarResponseDTO lugar,
        CategoriaResponseDTO categoria,
        String organizadorNombre,
        List<CursoResponseDTO> cursosPermitidos
) {}