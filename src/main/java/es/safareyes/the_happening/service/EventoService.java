package es.safareyes.the_happening.service;

import es.safareyes.the_happening.dtos.request.ActualizarEventoRequestDTO;
import es.safareyes.the_happening.dtos.request.CrearEventoRequestDTO;
import es.safareyes.the_happening.dtos.response.EventoDetalleResponseDTO;
import es.safareyes.the_happening.dtos.response.EventoResumenResponseDTO;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface EventoService {

    EventoDetalleResponseDTO crear(CrearEventoRequestDTO dto, Long organizadorId);

    EventoDetalleResponseDTO actualizar(Long id, ActualizarEventoRequestDTO dto, Long usuarioId, boolean esAdmin);

    EventoDetalleResponseDTO publicar(Long id, Long usuarioId, boolean esAdmin);

    EventoDetalleResponseDTO cancelar(Long id, String motivo, Long usuarioId, boolean esAdmin);

    EventoDetalleResponseDTO obtenerPorId(Long id);

    Page<EventoResumenResponseDTO> buscar(EstadoEvento estado,
                                          Long categoriaId,
                                          Long lugarId,
                                          Long cursoId,
                                          String texto,
                                          LocalDateTime desde,
                                          LocalDateTime hasta,
                                          Pageable pageable);

    Map<LocalDate, List<EventoResumenResponseDTO>> obtenerCalendario(int mes, int anio);
}