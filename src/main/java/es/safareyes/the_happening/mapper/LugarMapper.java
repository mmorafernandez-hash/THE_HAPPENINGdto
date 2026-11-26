package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.response.LugarResponseDTO;
import es.safareyes.the_happening.modelo.Lugar;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LugarMapper {

    LugarResponseDTO toResponseDTO(Lugar lugar);

    List<LugarResponseDTO> toResponseDTOList(List<Lugar> lugares);
}