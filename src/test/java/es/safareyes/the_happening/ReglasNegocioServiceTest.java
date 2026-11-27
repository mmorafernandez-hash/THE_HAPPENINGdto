package es.safareyes.the_happening;

import es.safareyes.the_happening.dtos.request.CrearEventoRequestDTO;
import es.safareyes.the_happening.dtos.request.CrearPublicacionRequestDTO;
import es.safareyes.the_happening.dtos.request.InscripcionRequestDTO;
import es.safareyes.the_happening.dtos.response.EventoDetalleResponseDTO;
import es.safareyes.the_happening.dtos.response.InscripcionResponseDTO;
import es.safareyes.the_happening.dtos.response.PublicacionResponseDTO;
import es.safareyes.the_happening.exception.AccesoDenegadoException;
import es.safareyes.the_happening.exception.ConflictoException;
import es.safareyes.the_happening.exception.ReglaNegocioException;
import es.safareyes.the_happening.mapper.EventoMapper;
import es.safareyes.the_happening.mapper.InscripcionMapper;
import es.safareyes.the_happening.modelo.*;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import es.safareyes.the_happening.modelo.enums.EstadoInscripcion;
import es.safareyes.the_happening.modelo.enums.TipoInscripcion;
import es.safareyes.the_happening.repositorios.*;
import es.safareyes.the_happening.service.impl.EventoServiceImpl;
import es.safareyes.the_happening.service.impl.InscripcionServiceImpl;
import es.safareyes.the_happening.service.impl.PublicacionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReglasNegocioServiceTest {

    @Mock private IEventoRepository eventoRepository;
    @Mock private ICategoriaRepository categoriaRepository;
    @Mock private ILugarRepository lugarRepository;
    @Mock private ICursoRepository cursoRepository;
    @Mock private IUsuarioRepository usuarioRepository;
    @Mock private IInscripcionRepository inscripcionRepository;
    @Mock private IPublicacionRepository publicacionRepository;
    @Mock private IFotoRepository fotoRepository;
    @Mock private EventoMapper eventoMapper;
    @Mock private InscripcionMapper inscripcionMapper;

    @InjectMocks private EventoServiceImpl eventoService;
    @InjectMocks private InscripcionServiceImpl inscripcionService;
    @InjectMocks private PublicacionServiceImpl publicacionService;

    private Usuario organizador;
    private Usuario estudiante;
    private Categoria categoria;
    private Lugar lugar;
    private Curso cursoDam;
    private Curso cursoDaw;

    @BeforeEach
    void setUp() {
        cursoDam = Curso.builder().id(1L).nombre("2º DAM").build();
        cursoDaw = Curso.builder().id(2L).nombre("2º DAW").build();

        organizador = Usuario.builder().id(10L).nombre("Profe").build();
        estudiante = Usuario.builder().id(20L).nombre("Alumno").email("alumno@safareyes.es").curso(cursoDam).build();

        categoria = Categoria.builder().id(1L).nombre("Académico").build();
        lugar = Lugar.builder().id(1L).nombre("Aula Magna").aforoMaximo(50).build();
    }

    // ==========================================
    // RN-01: Fechas, aforo y solapamiento (409)
    // ==========================================

    @Test
    @DisplayName("RN-01: Lanza ConflictoException (409) si hay solapamiento en el mismo lugar")
    void rn01_solapamientoLugarLanza409() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(5);
        LocalDateTime fin = inicio.plusHours(2);
        CrearEventoRequestDTO dto = new CrearEventoRequestDTO(
                "Charla Java", "Desc", null, inicio, fin, inicio.minusHours(1), 30, 1L, 1L, Set.of()
        );

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(organizador));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(lugarRepository.findById(1L)).thenReturn(Optional.of(lugar));
        when(eventoRepository.existeSolapamientoLugar(1L, inicio, fin, null)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> eventoService.crear(dto, 10L));
    }

    @Test
    @DisplayName("RN-01: Lanza ReglaNegocioException si el aforo supera el máximo del lugar")
    void rn01_aforoSuperaLugarFalla() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(5);
        CrearEventoRequestDTO dto = new CrearEventoRequestDTO(
                "Macro Evento", "Desc", null, inicio, inicio.plusHours(2), inicio, 100, 1L, 1L, Set.of()
        );

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(organizador));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(lugarRepository.findById(1L)).thenReturn(Optional.of(lugar));

        assertThrows(ReglaNegocioException.class, () -> eventoService.crear(dto, 10L));
    }

    // ==========================================
    // RN-02: Transiciones de estado
    // ==========================================

    @Test
    @DisplayName("RN-02: Publicar evento pasa de BORRADOR a PUBLICADO")
    void rn02_publicarEventoCambiaEstado() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(3);
        Evento evento = Evento.builder()
                .id(1L).titulo("Test").estado(EstadoEvento.BORRADOR)
                .inicio(inicio).fin(inicio.plusHours(2)).aforo(20)
                .lugar(lugar).categoria(categoria).organizador(organizador)
                .build();

        when(eventoRepository.findWithDetallesById(1L)).thenReturn(Optional.of(evento));
        when(eventoRepository.existeSolapamientoLugar(any(), any(), any(), any())).thenReturn(false);
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));
        when(eventoMapper.toDetalleDTO(any())).thenReturn(
                new EventoDetalleResponseDTO(1L, "Test", null, null, inicio, inicio.plusHours(2),
                        null, "PUBLICADO", 20, 0L, 0L, null, null, "Profe", List.of())
        );

        EventoDetalleResponseDTO res = eventoService.publicar(1L, 10L, false);
        assertEquals(EstadoEvento.PUBLICADO, evento.getEstado());
        assertEquals("PUBLICADO", res.estado());
    }

    // ==========================================
    // RN-03: Restricción por cursos (403)
    // ==========================================

    @Test
    @DisplayName("RN-03: Lanza AccesoDenegadoException (403) si el alumno no es del curso asignado")
    void rn03_cursoNoPermitidoLanza403() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(3);
        Evento eventoSoloDaw = Evento.builder()
                .id(1L).estado(EstadoEvento.PUBLICADO).inicio(inicio).fin(inicio.plusHours(2))
                .cursos(Set.of(cursoDaw))
                .build();

        when(eventoRepository.findWithDetallesById(1L)).thenReturn(Optional.of(eventoSoloDaw));
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(estudiante));

        assertThrows(AccesoDenegadoException.class,
                () -> inscripcionService.inscribir(1L, 20L, new InscripcionRequestDTO("ASISTIRE")));
    }

    // ==========================================
    // RN-04: Plazo y estado de inscripción (422)
    // ==========================================

    @Test
    @DisplayName("RN-04: Lanza ReglaNegocioException si el evento no está PUBLICADO")
    void rn04_eventoCerradoFalla() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        Evento eventoFinalizado = Evento.builder()
                .id(1L).estado(EstadoEvento.FINALIZADO).inicio(inicio).fin(inicio.plusHours(2))
                .build();

        when(eventoRepository.findWithDetallesById(1L)).thenReturn(Optional.of(eventoFinalizado));
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(estudiante));

        assertThrows(ReglaNegocioException.class,
                () -> inscripcionService.inscribir(1L, 20L, new InscripcionRequestDTO("ASISTIRE")));
    }

    // ==========================================
    // RN-05: Aforo, EN_ESPERA y promoción automática
    // ==========================================

    @Test
    @DisplayName("RN-05: Si el aforo está completo, la inscripción queda EN_ESPERA con posición")
    void rn05_aforoCompletoPasaAEnEspera() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(4);
        Evento eventoLleno = Evento.builder()
                .id(1L).titulo("Evento").estado(EstadoEvento.PUBLICADO).inicio(inicio).fin(inicio.plusHours(2))
                .aforo(10).cursos(Set.of())
                .build();

        when(eventoRepository.findWithDetallesById(1L)).thenReturn(Optional.of(eventoLleno));
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(estudiante));
        when(inscripcionRepository.findByUsuarioIdAndEventoId(20L, 1L)).thenReturn(Optional.empty());
        when(inscripcionRepository.countByEventoIdAndEstado(1L, EstadoInscripcion.CON_PLAZA)).thenReturn(10L);
        when(inscripcionRepository.countByEventoIdAndEstado(1L, EstadoInscripcion.EN_ESPERA)).thenReturn(2L);
        when(inscripcionRepository.save(any(Inscripcion.class))).thenAnswer(inv -> {
            Inscripcion i = inv.getArgument(0);
            i.setId(50L);
            assertEquals(EstadoInscripcion.EN_ESPERA, i.getEstado());
            assertEquals(3, i.getPosicionEspera());
            return i;
        });
        when(inscripcionMapper.toResponseDTO(any(Inscripcion.class))).thenAnswer(inv -> {
            Inscripcion i = inv.getArgument(0);
            return new InscripcionResponseDTO(
                    i.getId(),
                    20L,
                    "Alumno",
                    "alumno@safareyes.es",
                    1L,
                    "Evento",
                    i.getTipo().name(),
                    i.getAsistio(),
                    i.getFechaInscripcion()
            );
        });

        InscripcionResponseDTO res = inscripcionService.inscribir(1L, 20L, new InscripcionRequestDTO("ASISTIRE"));
        assertNotNull(res);
        assertEquals(50L, res.id());
        assertEquals("ASISTIRE", res.tipo());
        verify(inscripcionRepository).save(any(Inscripcion.class));
    }

    @Test
    @DisplayName("RN-05: Al borrarse alguien CON_PLAZA, promociona el primero EN_ESPERA")
    void rn05_cancelarConPlazaPromocionaEnEspera() {
        Inscripcion conPlaza = Inscripcion.builder()
                .id(1L).tipo(TipoInscripcion.ASISTIRE).estado(EstadoInscripcion.CON_PLAZA).build();
        Inscripcion enEspera = Inscripcion.builder()
                .id(2L).tipo(TipoInscripcion.ASISTIRE).estado(EstadoInscripcion.EN_ESPERA).posicionEspera(1).build();

        when(inscripcionRepository.findByUsuarioIdAndEventoId(20L, 1L)).thenReturn(Optional.of(conPlaza));
        when(inscripcionRepository.findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(1L, EstadoInscripcion.EN_ESPERA))
                .thenReturn(Optional.of(enEspera));

        inscripcionService.cancelarInscripcion(1L, 20L);

        verify(inscripcionRepository).delete(conPlaza);
        assertEquals(EstadoInscripcion.CON_PLAZA, enEspera.getEstado());
        assertNull(enEspera.getPosicionEspera());
        verify(inscripcionRepository).save(enEspera);
    }

    // ==========================================
    // RN-08: Pasar lista (solo organizador/admin y CON_PLAZA)
    // ==========================================

    @Test
    @DisplayName("RN-08: Solo organizador o admin pasa lista y solo a inscripciones CON_PLAZA")
    void rn08_pasarListaValidaPermisosYPlaza() {
        Evento evento = Evento.builder().id(1L).organizador(organizador).build();
        Inscripcion enEspera = Inscripcion.builder()
                .id(5L).evento(evento).estado(EstadoInscripcion.EN_ESPERA).build();

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(inscripcionRepository.findById(5L)).thenReturn(Optional.of(enEspera));

        assertThrows(AccesoDenegadoException.class,
                () -> inscripcionService.registrarAsistencia(1L, 5L, true, 20L, false));

        assertThrows(ReglaNegocioException.class,
                () -> inscripcionService.registrarAsistencia(1L, 5L, true, 10L, false));
    }

    // ==========================================
    // RN-09: Publicar resultados en FINALIZADO
    // ==========================================

    @Test
    @DisplayName("RN-09: Permite publicar crónica en evento FINALIZADO a asistente confirmado y bloquea si no está FINALIZADO")
    void rn09_publicarResultadosEnFinalizado() {
        Evento eventoPublicado = Evento.builder()
                .id(1L).estado(EstadoEvento.PUBLICADO).organizador(organizador).build();
        Evento eventoFinalizado = Evento.builder()
                .id(2L).estado(EstadoEvento.FINALIZADO).organizador(organizador).build();
        Inscripcion asistenciaConfirmada = Inscripcion.builder()
                .id(1L).evento(eventoFinalizado).usuario(estudiante).asistio(true).build();

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoPublicado));
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(estudiante));

        assertThrows(ReglaNegocioException.class,
                () -> publicacionService.crear(1L, new CrearPublicacionRequestDTO("Gran evento", List.of()), 20L, false));

        when(eventoRepository.findById(2L)).thenReturn(Optional.of(eventoFinalizado));
        when(inscripcionRepository.findByUsuarioIdAndEventoId(20L, 2L)).thenReturn(Optional.of(asistenciaConfirmada));
        when(publicacionRepository.save(any(Publicacion.class))).thenAnswer(inv -> {
            Publicacion p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        PublicacionResponseDTO res = publicacionService.crear(2L, new CrearPublicacionRequestDTO("¡Estuvo genial!", List.of()), 20L, false);
        assertEquals(99L, res.id());
        assertEquals("¡Estuvo genial!", res.contenido());
    }
}