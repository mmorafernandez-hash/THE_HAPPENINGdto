package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.response.CategoriaResponseDTO;

import java.util.List;

public interface CategoriaService {

    List<CategoriaResponseDTO> listarTodas();
}