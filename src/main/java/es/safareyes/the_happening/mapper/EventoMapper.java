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

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {CategoriaMapper.class, LugarMapper.class, CursoMapper.class}
)
public interface EventoMapper {

    // DTO de creación -> Entidad (las relaciones categoria, lugar, cursos y organizador las asigna el servicio)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    Evento toEntity(CrearEventoRequestDTO dto);

    // Actualización parcial ignorando los campos nulos del DTO
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "lugar", ignore = true)
    @Mapping(target = "organizador", ignore = true)
    @Mapping(target = "cursos", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    void actualizarDesdeDTO(ActualizarEventoRequestDTO dto, @MappingTarget Evento evento);

    // Entidad -> DTO resumen para listados paginados
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    @Mapping(target = "categoriaIcono", source = "categoria.icono")
    @Mapping(target = "categoriaColor", source = "categoria.color")
    @Mapping(target = "lugarNombre", source = "lugar.nombre")
    @Mapping(target = "plazasLibres", ignore = true)
    EventoResumenResponseDTO toResumenDTO(Evento evento);

    List<EventoResumenResponseDTO> toResumenDTOList(List<Evento> eventos);

    // Entidad -> DTO detalle completo (reutiliza CategoriaMapper, LugarMapper y CursoMapper)
    @Mapping(target = "organizadorNombre", source = "organizador.nombre")
    @Mapping(target = "plazasLibres", ignore = true)
    EventoDetalleResponseDTO toDetalleDTO(Evento evento);
}