package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.response.LugarResponseDTO;

import java.util.List;

public interface LugarService {

    List<LugarResponseDTO> listarTodos();
}