package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.response.CursoResponseDTO;
import es.safareyes.the_happening.modelo.Curso;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CursoMapper {

    CursoResponseDTO toResponseDTO(Curso curso);

    List<CursoResponseDTO> toResponseDTOList(List<Curso> cursos);
}