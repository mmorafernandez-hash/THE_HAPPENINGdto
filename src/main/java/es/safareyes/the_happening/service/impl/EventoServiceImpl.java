package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.request.ActualizarEventoRequestDTO;
import es.safareyes.the_happening.dtos.request.CrearEventoRequestDTO;
import es.safareyes.the_happening.dtos.response.EventoDetalleResponseDTO;
import es.safareyes.the_happening.dtos.response.EventoResumenResponseDTO;
import es.safareyes.the_happening.exception.AccesoDenegadoException;
import es.safareyes.the_happening.exception.ConflictoException;
import es.safareyes.the_happening.exception.RecursoNoEncontradoException;
import es.safareyes.the_happening.exception.ReglaNegocioException;
import es.safareyes.the_happening.mapper.EventoMapper;
import es.safareyes.the_happening.modelo.Categoria;
import es.safareyes.the_happening.modelo.Curso;
import es.safareyes.the_happening.modelo.Evento;
import es.safareyes.the_happening.modelo.Lugar;
import es.safareyes.the_happening.modelo.Usuario;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.modelo.enums.TipoInscripcion;
import es.safareyes.the_happening.repositorios.ICategoriaRepository;
import es.safareyes.the_happening.repositorios.ICursoRepository;
import es.safareyes.the_happening.repositorios.IEventoRepository;
import es.safareyes.the_happening.repositorios.ILugarRepository;
import es.safareyes.the_happening.repositorios.IUsuarioRepository;
import es.safareyes.the_happening.service.EventoService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventoServiceImpl implements EventoService {

    private final IEventoRepository eventoRepository;
    private final ICategoriaRepository categoriaRepository;
    private final ILugarRepository lugarRepository;
    private final ICursoRepository cursoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final EventoMapper eventoMapper;

    @Override
    @Transactional
    public EventoDetalleResponseDTO crear(CrearEventoRequestDTO dto, Long organizadorId) {
        Usuario organizador = usuarioRepository.findById(organizadorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario organizador no encontrado con id: " + organizadorId));

        Categoria categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con id: " + dto.categoriaId()));

        Lugar lugar = lugarRepository.findById(dto.lugarId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Lugar no encontrado con id: " + dto.lugarId()));

        validarFechasYAforo(dto.inicio(), dto.fin(), dto.fechaLimiteInscripcion(), dto.aforoMaximo(), lugar);
        validarSolapamiento(lugar.getId(), dto.inicio(), dto.fin(), null);

        Evento evento = eventoMapper.toEntity(dto);
        evento.setEstado(EstadoEvento.BORRADOR);
        evento.setCategoria(categoria);
        evento.setLugar(lugar);
        evento.setOrganizador(organizador);
        evento.setCursos(resolverCursos(dto.cursoIds()));

        Evento guardado = eventoRepository.save(evento);
        log.info("Evento '{}' creado en estado BORRADOR por organizador {}", guardado.getTitulo(), organizadorId);

        return mapearDetalleConContadores(guardado);
    }

    @Override
    @Transactional
    public EventoDetalleResponseDTO actualizar(Long id, ActualizarEventoRequestDTO dto, Long usuarioId, boolean esAdmin) {
        Evento evento = eventoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + id));

        validarPermisoEdicion(evento, usuarioId, esAdmin);

        if (evento.getEstado() == EstadoEvento.CANCELADO || evento.getEstado() == EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("No se puede editar un evento en estado " + evento.getEstado());
        }

        eventoMapper.actualizarDesdeDTO(dto, evento);

        if (dto.categoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.categoriaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con id: " + dto.categoriaId()));
            evento.setCategoria(categoria);
        }

        if (dto.lugarId() != null) {
            Lugar lugar = lugarRepository.findById(dto.lugarId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Lugar no encontrado con id: " + dto.lugarId()));
            evento.setLugar(lugar);
        }

        if (dto.cursoIds() != null) {
            evento.setCursos(resolverCursos(dto.cursoIds()));
        }

        validarFechasYAforo(evento.getInicio(), evento.getFin(), evento.getFechaLimiteInscripcion(), evento.getAforo(), evento.getLugar());
        validarSolapamiento(evento.getLugar().getId(), evento.getInicio(), evento.getFin(), evento.getId());

        Evento actualizado = eventoRepository.save(evento);
        log.info("Evento {} actualizado por usuario {}", id, usuarioId);

        return mapearDetalleConContadores(actualizado);
    }

    @Override
    @Transactional
    public EventoDetalleResponseDTO publicar(Long id, Long usuarioId, boolean esAdmin) {
        Evento evento = eventoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + id));

        validarPermisoEdicion(evento, usuarioId, esAdmin);

        if (evento.getEstado() != EstadoEvento.BORRADOR) {
            throw new ReglaNegocioException("Solo se puede publicar un evento que esté en estado BORRADOR");
        }

        validarFechasYAforo(evento.getInicio(), evento.getFin(), evento.getFechaLimiteInscripcion(), evento.getAforo(), evento.getLugar());
        validarSolapamiento(evento.getLugar().getId(), evento.getInicio(), evento.getFin(), evento.getId());

        evento.setEstado(EstadoEvento.PUBLICADO);
        Evento publicado = eventoRepository.save(evento);
        log.info("Evento {} publicado por usuario {}", id, usuarioId);

        return mapearDetalleConContadores(publicado);
    }

    @Override
    @Transactional
    public EventoDetalleResponseDTO cancelar(Long id, String motivo, Long usuarioId, boolean esAdmin) {
        Evento evento = eventoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + id));

        validarPermisoEdicion(evento, usuarioId, esAdmin);

        if (evento.getEstado() == EstadoEvento.FINALIZADO || evento.getEstado() == EstadoEvento.CANCELADO) {
            throw new ReglaNegocioException("El evento ya está en estado " + evento.getEstado());
        }

        evento.setEstado(EstadoEvento.CANCELADO);
        Evento cancelado = eventoRepository.save(evento);
        log.info("Evento {} cancelado por usuario {}. Motivo: {}", id, usuarioId, motivo);

        return mapearDetalleConContadores(cancelado);
    }

    @Override
    public EventoDetalleResponseDTO obtenerPorId(Long id) {
        Evento evento = eventoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + id));
        return mapearDetalleConContadores(evento);
    }

    @Override
    public Page<EventoResumenResponseDTO> buscar(EstadoEvento estado,
                                                 Long categoriaId,
                                                 Long lugarId,
                                                 Long cursoId,
                                                 String texto,
                                                 LocalDateTime desde,
                                                 LocalDateTime hasta,
                                                 Pageable pageable) {
        Specification<Evento> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (categoriaId != null) {
                predicates.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (lugarId != null) {
                predicates.add(cb.equal(root.get("lugar").get("id"), lugarId));
            }
            if (cursoId != null) {
                query.distinct(true);
                Join<Evento, Curso> cursoJoin = root.join("cursos", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.equal(cursoJoin.get("id"), cursoId),
                        cb.isEmpty(root.get("cursos"))
                ));
            }
            if (texto != null && !texto.isBlank()) {
                String pattern = "%" + texto.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), pattern),
                        cb.like(cb.lower(root.get("descripcion")), pattern)
                ));
            }
            if (desde != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("inicio"), desde));
            }
            if (hasta != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("inicio"), hasta));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return eventoRepository.findAll(spec, pageable).map(this::mapearResumenConContadores);
    }

    @Override
    public Map<LocalDate, List<EventoResumenResponseDTO>> obtenerCalendario(int mes, int anio) {
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDateTime inicioMes = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime finMes = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        Specification<Evento> spec = (root, query, cb) -> cb.and(
                cb.greaterThanOrEqualTo(root.get("inicio"), inicioMes),
                cb.lessThanOrEqualTo(root.get("inicio"), finMes)
        );

        return eventoRepository.findAll(spec).stream()
                .sorted((a, b) -> a.getInicio().compareTo(b.getInicio()))
                .map(this::mapearResumenConContadores)
                .collect(Collectors.groupingBy(
                        dto -> dto.inicio().toLocalDate(),
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    // ==========================================
    // MÉTODOS PRIVADOS DE VALIDACIÓN (RN-01, RN-02, RN-06)
    // ==========================================

    private void validarPermisoEdicion(Evento evento, Long usuarioId, boolean esAdmin) {
        if (!esAdmin && !evento.getOrganizador().getId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo el organizador creador del evento o un administrador puede modificarlo");
        }
    }

    private void validarFechasYAforo(LocalDateTime inicio,
                                     LocalDateTime fin,
                                     LocalDateTime fechaLimite,
                                     Integer aforo,
                                     Lugar lugar) {
        if (inicio != null && fin != null && !fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
        if (fechaLimite != null && inicio != null && fechaLimite.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha límite de inscripción no puede ser posterior al inicio del evento");
        }
        if (aforo != null && lugar.getAforoMaximo() != null && aforo > lugar.getAforoMaximo()) {
            throw new ReglaNegocioException(
                    "El aforo del evento (" + aforo + ") supera el aforo máximo del lugar (" + lugar.getAforoMaximo() + ")"
            );
        }
    }

    private void validarSolapamiento(Long lugarId, LocalDateTime inicio, LocalDateTime fin, Long eventoIdExcluir) {
        if (eventoRepository.existeSolapamientoLugar(lugarId, inicio, fin, eventoIdExcluir)) {
            throw new ConflictoException("Ya existe otro evento activo en ese mismo lugar y franja horaria");
        }
    }

    private Set<Curso> resolverCursos(Set<Long> cursoIds) {
        if (cursoIds == null || cursoIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Curso> encontrados = cursoRepository.findAllById(cursoIds);
        if (encontrados.size() != cursoIds.size()) {
            throw new RecursoNoEncontradoException("Alguno de los cursos indicados no existe");
        }
        return new HashSet<>(encontrados);
    }

    private EventoDetalleResponseDTO mapearDetalleConContadores(Evento evento) {
        EventoDetalleResponseDTO base = eventoMapper.toDetalleDTO(evento);
        long confirmados = evento.getInscripciones() != null
                ? evento.getInscripciones().stream()
                .filter(i -> i.getTipo() == TipoInscripcion.ASISTIRE
                        && (i.getEstado() == EstadoInscripcion.CON_PLAZA || i.getEstado() == EstadoInscripcion.CONFIRMADA))
                .count()
                : 0L;
        long interesados = evento.getInscripciones() != null
                ? evento.getInscripciones().stream()
                .filter(i -> i.getTipo() == TipoInscripcion.ME_INTERESA)
                .count()
                : 0L;

        return new EventoDetalleResponseDTO(
                base.id(),
                base.titulo(),
                base.descripcion(),
                base.requisitos(),
                base.inicio(),
                base.fin(),
                base.fechaLimiteInscripcion(),
                base.estado(),
                base.aforoMaximo(),
                confirmados,
                interesados,
                base.lugar(),
                base.categoria(),
                base.organizadorNombre(),
                base.cursosPermitidos()
        );
    }

    private EventoResumenResponseDTO mapearResumenConContadores(Evento evento) {
        EventoResumenResponseDTO base = eventoMapper.toResumenDTO(evento);
        long confirmados = evento.getInscripciones() != null
                ? evento.getInscripciones().stream()
                .filter(i -> i.getTipo() == TipoInscripcion.ASISTIRE
                        && (i.getEstado() == EstadoInscripcion.CON_PLAZA || i.getEstado() == EstadoInscripcion.CONFIRMADA))
                .count()
                : 0L;

        return new EventoResumenResponseDTO(
                base.id(),
                base.titulo(),
                base.inicio(),
                base.fin(),
                base.estado(),
                base.aforoMaximo(),
                confirmados,
                base.lugarNombre(),
                base.categoriaNombre(),
                base.categoriaColor()
        );
    }
}