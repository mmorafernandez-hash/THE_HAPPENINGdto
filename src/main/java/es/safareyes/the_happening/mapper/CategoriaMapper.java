package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.response.CategoriaResponseDTO;
import es.safareyes.the_happening.modelo.Categoria;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    CategoriaResponseDTO toResponseDTO(Categoria categoria);

    List<CategoriaResponseDTO> toResponseDTOList(List<Categoria> categorias);
}