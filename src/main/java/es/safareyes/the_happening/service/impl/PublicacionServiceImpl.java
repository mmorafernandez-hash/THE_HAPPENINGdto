package es.safareyes.the_happening.service.impl;

import es.safareyes.the_happening.dtos.request.CrearPublicacionRequestDTO;
import es.safareyes.the_happening.dtos.response.PublicacionResponseDTO;
import es.safareyes.the_happening.exception.AccesoDenegadoException;
import es.safareyes.the_happening.exception.RecursoNoEncontradoException;
import es.safareyes.the_happening.exception.ReglaNegocioException;
import es.safareyes.the_happening.modelo.Evento;
import es.safareyes.the_happening.modelo.Foto;
import es.safareyes.the_happening.modelo.Publicacion;
import es.safareyes.the_happening.modelo.Usuario;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import es.safareyes.the_happening.repositorios.IEventoRepository;
import es.safareyes.the_happening.repositorios.IFotoRepository;
import es.safareyes.the_happening.repositorios.IInscripcionRepository;
import es.safareyes.the_happening.repositorios.IPublicacionRepository;
import es.safareyes.the_happening.repositorios.IUsuarioRepository;
import es.safareyes.the_happening.service.PublicacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicacionServiceImpl implements PublicacionService {

    private final IPublicacionRepository publicacionRepository;
    private final IFotoRepository fotoRepository;
    private final IEventoRepository eventoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IInscripcionRepository inscripcionRepository;

    @Override
    @Transactional
    public PublicacionResponseDTO crear(Long eventoId, CrearPublicacionRequestDTO dto, Long usuarioId, boolean esAdmin) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + eventoId));

        Usuario autor = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + usuarioId));

        // RN-09: Solo se publican resultados en eventos FINALIZADO
        if (evento.getEstado() != EstadoEvento.FINALIZADO) {
            throw new ReglaNegocioException("Solo se pueden publicar resultados en eventos FINALIZADO");
        }

        // RN-09: Solo organizador, admin o estudiante con asistencia confirmada
        boolean esOrganizador = evento.getOrganizador().getId().equals(usuarioId);
        boolean tieneAsistenciaConfirmada = inscripcionRepository.findByUsuarioIdAndEventoId(usuarioId, eventoId)
                .map(i -> Boolean.TRUE.equals(i.getAsistio()))
                .orElse(false);

        if (!esAdmin && !esOrganizador && !tieneAsistenciaConfirmada) {
            throw new AccesoDenegadoException("Solo el organizador o asistentes confirmados pueden publicar resultados");
        }

        // RN-09: Texto de 1 a 2.000 caracteres y hasta 10 fotos
        String texto = dto.contenido() != null ? dto.contenido().trim() : "";
        if (texto.isEmpty() || texto.length() > 2000) {
            throw new ReglaNegocioException("El texto de la publicación debe tener entre 1 y 2.000 caracteres");
        }
        if (dto.urlsFotos() != null && dto.urlsFotos().size() > 10) {
            throw new ReglaNegocioException("Una publicación no puede tener más de 10 fotos");
        }

        LocalDateTime ahora = LocalDateTime.now();

        Publicacion publicacion = Publicacion.builder()
                .evento(evento)
                .autor(autor)
                .texto(texto)
                .fecha(ahora)
                .build();

        Publicacion guardada = publicacionRepository.save(publicacion);

        List<String> urlsGuardadas = new ArrayList<>();
        if (dto.urlsFotos() != null && !dto.urlsFotos().isEmpty()) {
            List<Foto> fotos = new ArrayList<>();
            int orden = 1;
            for (String url : dto.urlsFotos()) {
                if (url != null && !url.isBlank()) {
                    String limpia = url.trim();
                    fotos.add(Foto.builder()
                            .publicacion(guardada)
                            .claveDisco(limpia)
                            .nombreOriginal(limpia)
                            .orden(orden++)
                            .creadoEn(ahora)
                            .build());
                    urlsGuardadas.add(limpia);
                }
            }
            if (!fotos.isEmpty()) {
                fotoRepository.saveAll(fotos);
            }
        }

        log.info("Publicación {} creada en evento {} por usuario {}", guardada.getId(), eventoId, usuarioId);

        return new PublicacionResponseDTO(
                guardada.getId(),
                evento.getId(),
                guardada.getTexto(),
                guardada.getFecha(),
                autor.getNombre(),
                urlsGuardadas
        );
    }

    @Override
    public List<PublicacionResponseDTO> listarPorEvento(Long eventoId) {
        if (!eventoRepository.existsById(eventoId)) {
            throw new RecursoNoEncontradoException("Evento no encontrado con id: " + eventoId);
        }

        return publicacionRepository.findByEventoIdOrderByIdDesc(eventoId)
                .stream()
                .map(this::mapearAResponse)
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(Long eventoId, Long publicacionId, Long usuarioId, boolean esAdmin) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada con id: " + publicacionId));

        if (!publicacion.getEvento().getId().equals(eventoId)) {
            throw new ReglaNegocioException("La publicación no pertenece al evento indicado");
        }

        boolean esAutor = publicacion.getAutor().getId().equals(usuarioId);
        boolean esOrganizadorEvento = publicacion.getEvento().getOrganizador().getId().equals(usuarioId);

        if (!esAdmin && !esAutor && !esOrganizadorEvento) {
            throw new AccesoDenegadoException("No tienes permiso para eliminar esta publicación");
        }

        List<Foto> fotos = fotoRepository.findByPublicacionId(publicacionId);
        if (!fotos.isEmpty()) {
            fotoRepository.deleteAll(fotos);
        }

        publicacionRepository.delete(publicacion);
        log.info("Publicación {} eliminada del evento {} por usuario {}", publicacionId, eventoId, usuarioId);
    }

    private PublicacionResponseDTO mapearAResponse(Publicacion publicacion) {
        List<String> urls = fotoRepository.findByPublicacionIdOrderByOrdenAsc(publicacion.getId())
                .stream()
                .map(Foto::getClaveDisco)
                .toList();

        return new PublicacionResponseDTO(
                publicacion.getId(),
                publicacion.getEvento().getId(),
                publicacion.getTexto(),
                publicacion.getFecha(),
                publicacion.getAutor().getNombre(),
                urls
        );
    }
}