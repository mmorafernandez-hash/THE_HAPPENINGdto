package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.request.CrearPublicacionRequestDTO;
import es.safareyes.the_happening.dtos.response.PublicacionResponseDTO;
import es.safareyes.the_happening.modelo.Publicacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PublicacionMapper {

    // DTO de creación -> Entidad
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evento", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "creadaEn", ignore = true)
    Publicacion toEntity(CrearPublicacionRequestDTO dto);

    // Entidad -> DTO de respuesta
    @Mapping(target = "eventoId", source = "evento.id")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNombre", source = "autor.nombre")
    @Mapping(target = "fotosUrls", expression = "java(java.util.Collections.emptyList())")
    PublicacionResponseDTO toResponseDTO(Publicacion publicacion);

    List<PublicacionResponseDTO> toResponseDTOList(List<Publicacion> publicaciones);
}
