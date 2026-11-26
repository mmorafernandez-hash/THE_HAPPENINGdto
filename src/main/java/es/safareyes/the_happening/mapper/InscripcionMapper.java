package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.response.InscripcionResponseDTO;
import es.safareyes.the_happening.modelo.Inscripcion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InscripcionMapper {

    @Mapping(target = "eventoId", source = "evento.id")
    @Mapping(target = "eventoTitulo", source = "evento.titulo")
    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "usuarioNombre", source = "usuario.nombre")
    @Mapping(target = "cursoNombre", source = "usuario.curso.nombre")
    InscripcionResponseDTO toResponseDTO(Inscripcion inscripcion);

    List<InscripcionResponseDTO> toResponseDTOList(List<Inscripcion> inscripciones);
}