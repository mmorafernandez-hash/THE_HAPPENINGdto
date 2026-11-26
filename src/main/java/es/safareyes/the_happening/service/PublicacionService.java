package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.request.CrearPublicacionRequestDTO;
import es.safareyes.the_happening.dtos.response.PublicacionResponseDTO;

import java.util.List;

public interface PublicacionService {

    PublicacionResponseDTO crear(Long eventoId, CrearPublicacionRequestDTO dto, Long usuarioId, boolean esAdmin);

    List<PublicacionResponseDTO> listarPorEvento(Long eventoId);

    void eliminar(Long eventoId, Long publicacionId, Long usuarioId, boolean esAdmin);
}