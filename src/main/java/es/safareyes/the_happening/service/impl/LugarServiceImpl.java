package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.response.LugarResponseDTO;
import es.safareyes.the_happening.mapper.LugarMapper;
import es.safareyes.the_happening.repositorios.ILugarRepository;
import es.safareyes.the_happening.service.LugarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LugarServiceImpl implements LugarService {

    private final ILugarRepository lugarRepository;
    private final LugarMapper lugarMapper;

    @Override
    public List<LugarResponseDTO> listarTodos() {
        log.debug("Consultando todos los lugares y sus aforos");
        return lugarMapper.toResponseDTOList(lugarRepository.findAll());
    }
}