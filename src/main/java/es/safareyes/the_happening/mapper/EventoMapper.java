package es.safareyes.the_happening.mapper;

import es.safareyes.the_happening.dtos.request.ActualizarEventoRequestDTO;
import es.safareyes.the_happening.dtos.request.CrearEventoRequestDTO;
import es.safareyes.the_happening.dtos.response.EventoDetalleResponseDTO;
import es.safareyes.the_happening.dtos.response.EventoResumenResponseDTO;
import es.safareyes.the_happening.modelo.Evento;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        uses = {CategoriaMapper.class, LugarMapper.class, CursoMapper.class}
)
public interface EventoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "aforo", source = "aforoMaximo")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "inscripciones", ignore = true)
    @Mapping(target = "publicaciones", ignore = true)
    Evento toEntity(CrearEventoRequestDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "aforo", source = "aforoMaximo")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "inscripciones", ignore = true)
    @Mapping(target = "publicaciones", ignore = true)
    void actualizarDesdeDTO(ActualizarEventoRequestDTO dto, @MappingTarget Evento evento);

    @Mapping(target = "aforoMaximo", source = "aforo")
    @Mapping(target = "inscritosConfirmados", constant = "0L")
    @Mapping(target = "lugarNombre", source = "lugar.nombre")
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    @Mapping(target = "categoriaColor", source = "categoria.color")
    EventoResumenResponseDTO toResumenDTO(Evento evento);

    @Mapping(target = "aforoMaximo", source = "aforo")
    @Mapping(target = "inscritosConfirmados", constant = "0L")
    @Mapping(target = "interesados", constant = "0L")
    @Mapping(target = "organizadorNombre", source = "organizador.nombre")
    @Mapping(target = "cursosPermitidos", source = "cursos")
    EventoDetalleResponseDTO toDetalleDTO(Evento evento);
}