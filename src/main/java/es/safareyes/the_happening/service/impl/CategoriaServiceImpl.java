package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.response.CategoriaResponseDTO;
import es.safareyes.the_happening.mapper.CategoriaMapper;
import es.safareyes.the_happening.repositorios.ICategoriaRepository;
import es.safareyes.the_happening.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService {

    private final ICategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    public List<CategoriaResponseDTO> listarTodas() {
        log.debug("Consultando todas las categorías de eventos");
        return categoriaMapper.toResponseDTOList(categoriaRepository.findAll());
    }
}