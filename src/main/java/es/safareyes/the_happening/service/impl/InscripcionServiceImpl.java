package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.request.InscripcionRequestDTO;
import es.safareyes.the_happening.dtos.response.InscripcionResponseDTO;
import es.safareyes.the_happening.exception.AccesoDenegadoException;
import es.safareyes.the_happening.exception.ConflictoException;
import es.safareyes.the_happening.exception.RecursoNoEncontradoException;
import es.safareyes.the_happening.exception.ReglaNegocioException;
import es.safareyes.the_happening.mapper.InscripcionMapper;
import es.safareyes.the_happening.modelo.Evento;
import es.safareyes.the_happening.modelo.Inscripcion;
import es.safareyes.the_happening.modelo.Usuario;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.modelo.enums.TipoInscripcion;
import es.safareyes.the_happening.repositorios.IEventoRepository;
import es.safareyes.the_happening.repositorios.IInscripcionRepository;
import es.safareyes.the_happening.repositorios.IUsuarioRepository;
import es.safareyes.the_happening.service.InscripcionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InscripcionServiceImpl implements InscripcionService {

    private final IInscripcionRepository inscripcionRepository;
    private final IEventoRepository eventoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional
    public InscripcionResponseDTO inscribir(Long eventoId, Long usuarioId, InscripcionRequestDTO dto) {
        Evento evento = eventoRepository.findWithDetallesById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + eventoId));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + usuarioId));

        // RN-04: Solo se admite inscripción en eventos PUBLICADOS y dentro de plazo
        if (evento.getEstado() != EstadoEvento.PUBLICADO) {
            throw new ReglaNegocioException("Solo puedes inscribirte a eventos publicados");
        }
        LocalDateTime ahora = LocalDateTime.now();
        if (evento.getFechaLimiteInscripcion() != null && ahora.isAfter(evento.getFechaLimiteInscripcion())) {
            throw new ReglaNegocioException("El plazo de inscripción para este evento ya ha finalizado");
        }
        if (ahora.isAfter(evento.getFin())) {
            throw new ReglaNegocioException("El evento ya ha finalizado");
        }

        // RN-03: Validar restricción por curso si el evento no es abierto a todos
        if (evento.getCursos() != null && !evento.getCursos().isEmpty()) {
            boolean perteneceACurso = usuario.getCurso() != null &&
                    evento.getCursos().stream().anyMatch(c -> c.getId().equals(usuario.getCurso().getId()));
            if (!perteneceACurso) {
                throw new AccesoDenegadoException("Este evento está restringido a determinados cursos y no pertenece al tuyo");
            }
        }

        TipoInscripcion tipoSolicitado = TipoInscripcion.valueOf(dto.tipo());
        Optional<Inscripcion> existenteOpt = inscripcionRepository.findByUsuarioIdAndEventoId(usuarioId, eventoId);

        if (existenteOpt.isPresent()) {
            Inscripcion existente = existenteOpt.get();
            if (existente.getTipo() == tipoSolicitado) {
                throw new ConflictoException("Ya estás registrado en este evento con el tipo " + tipoSolicitado);
            }
            // Si cambia de ME_INTERESA a ASISTIRE (o viceversa), actualizamos la inscripción
            return actualizarTipoInscripcion(existente, evento, tipoSolicitado);
        }

        // Nueva inscripción: calcular estado y posición en espera si es ASISTIRE (RN-05)
        EstadoInscripcion estado = EstadoInscripcion.CON_PLAZA;
        Integer posicionEspera = null;

        if (tipoSolicitado == TipoInscripcion.ASISTIRE && evento.getAforo() != null) {
            long confirmados = inscripcionRepository.countByEventoIdAndEstado(eventoId, EstadoInscripcion.CON_PLAZA);
            if (confirmados >= evento.getAforo()) {
                estado = EstadoInscripcion.EN_ESPERA;
                long enEspera = inscripcionRepository.countByEventoIdAndEstado(eventoId, EstadoInscripcion.EN_ESPERA);
                posicionEspera = (int) enEspera + 1;
            }
        }

        Inscripcion nueva = Inscripcion.builder()
                .evento(evento)
                .usuario(usuario)
                .tipo(tipoSolicitado)
                .estado(estado)
                .posicionEspera(posicionEspera)
                .asistio(false)
                .fechaInscripcion(ahora)
                .build();

        Inscripcion guardada = inscripcionRepository.save(nueva);
        log.info("Usuario {} inscrito en evento {} como {} ({})", usuarioId, eventoId, tipoSolicitado, estado);

        return inscripcionMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional
    public void cancelarInscripcion(Long eventoId, Long usuarioId) {
        Inscripcion inscripcion = inscripcionRepository.findByUsuarioIdAndEventoId(usuarioId, eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes ninguna inscripción en este evento"));

        boolean liberabaPlaza = inscripcion.getTipo() == TipoInscripcion.ASISTIRE
                && inscripcion.getEstado() == EstadoInscripcion.CON_PLAZA;

        inscripcionRepository.delete(inscripcion);
        log.info("Usuario {} canceló su inscripción en evento {}", usuarioId, eventoId);

        // RN-05: Si liberó una plaza con plaza asignada, promocionamos al primero en lista de espera
        if (liberabaPlaza) {
            promocionarSiguienteEnEspera(eventoId);
        }
    }

    @Override
    @Transactional
    public InscripcionResponseDTO registrarAsistencia(Long eventoId,
                                                      Long inscripcionId,
                                                      boolean asistio,
                                                      Long usuarioSolicitanteId,
                                                      boolean esAdmin) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + eventoId));

        // RN-08: Solo el organizador del evento o un administrador pasa lista
        if (!esAdmin && !evento.getOrganizador().getId().equals(usuarioSolicitanteId)) {
            throw new AccesoDenegadoException("Solo el organizador del evento o un administrador puede pasar lista");
        }

        Inscripcion inscripcion = inscripcionRepository.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción no encontrada con id: " + inscripcionId));

        if (!inscripcion.getEvento().getId().equals(eventoId)) {
            throw new ReglaNegocioException("La inscripción no pertenece al evento indicado");
        }

        // RN-08: Solo de inscripciones con plaza
        if (inscripcion.getEstado() != EstadoInscripcion.CON_PLAZA) {
            throw new ReglaNegocioException("Solo se puede registrar asistencia de inscripciones con plaza (CON_PLAZA)");
        }

        inscripcion.setAsistio(asistio);
        Inscripcion actualizada = inscripcionRepository.save(inscripcion);
        log.info("Asistencia actualizada a {} para inscripción {} en evento {}", asistio, inscripcionId, eventoId);

        return inscripcionMapper.toResponseDTO(actualizada);
    }

    @Override
    public Page<InscripcionResponseDTO> listarPorEvento(Long eventoId, Pageable pageable) {
        if (!eventoRepository.existsById(eventoId)) {
            throw new RecursoNoEncontradoException("Evento no encontrado con id: " + eventoId);
        }
        return inscripcionRepository.findByEventoId(eventoId, pageable)
                .map(inscripcionMapper::toResponseDTO);
    }

    @Override
    public List<InscripcionResponseDTO> listarMisInscripciones(Long usuarioId) {
        return inscripcionMapper.toResponseDTOList(inscripcionRepository.findByUsuarioId(usuarioId));
    }

    // ==========================================
    // MÉTODOS PRIVADOS DE APOYO (RN-05)
    // ==========================================

    private InscripcionResponseDTO actualizarTipoInscripcion(Inscripcion existente,
                                                             Evento evento,
                                                             TipoInscripcion nuevoTipo) {
        boolean estabaConfirmado = existente.getTipo() == TipoInscripcion.ASISTIRE
                && existente.getEstado() == EstadoInscripcion.CON_PLAZA;

        existente.setTipo(nuevoTipo);
        existente.setFechaInscripcion(LocalDateTime.now());

        if (nuevoTipo == TipoInscripcion.ME_INTERESA) {
            existente.setEstado(EstadoInscripcion.CON_PLAZA);
            existente.setPosicionEspera(null);
            Inscripcion guardada = inscripcionRepository.save(existente);
            if (estabaConfirmado) {
                promocionarSiguienteEnEspera(evento.getId());
            }
            return inscripcionMapper.toResponseDTO(guardada);
        }

        // Pasa de ME_INTERESA a ASISTIRE: comprobar aforo
        if (evento.getAforo() != null) {
            long confirmados = inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.CON_PLAZA);
            if (confirmados >= evento.getAforo()) {
                existente.setEstado(EstadoInscripcion.EN_ESPERA);
                long enEspera = inscripcionRepository.countByEventoIdAndEstado(evento.getId(), EstadoInscripcion.EN_ESPERA);
                existente.setPosicionEspera((int) enEspera + 1);
            } else {
                existente.setEstado(EstadoInscripcion.CON_PLAZA);
                existente.setPosicionEspera(null);
            }
        } else {
            existente.setEstado(EstadoInscripcion.CON_PLAZA);
            existente.setPosicionEspera(null);
        }

        return inscripcionMapper.toResponseDTO(inscripcionRepository.save(existente));
    }

    private void promocionarSiguienteEnEspera(Long eventoId) {
        inscripcionRepository
                .findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(eventoId, EstadoInscripcion.EN_ESPERA)
                .ifPresent(siguiente -> {
                    siguiente.setEstado(EstadoInscripcion.CON_PLAZA);
                    siguiente.setPosicionEspera(null);
                    inscripcionRepository.save(siguiente);
                    log.info("Inscripción {} promocionada automáticamente de EN_ESPERA a CON_PLAZA en evento {}",
                            siguiente.getId(), eventoId);
                });
    }
}