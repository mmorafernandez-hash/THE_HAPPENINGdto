package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.request.InscripcionRequestDTO;
import es.safareyes.the_happening.dtos.response.InscripcionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InscripcionService {

    InscripcionResponseDTO inscribir(Long eventoId, Long usuarioId, InscripcionRequestDTO dto);

    void cancelarInscripcion(Long eventoId, Long usuarioId);

    InscripcionResponseDTO registrarAsistencia(Long eventoId, Long inscripcionId, boolean asistio, Long usuarioSolicitanteId, boolean esAdmin);

    Page<InscripcionResponseDTO> listarPorEvento(Long eventoId, Pageable pageable);

    List<InscripcionResponseDTO> listarMisInscripciones(Long usuarioId);
}