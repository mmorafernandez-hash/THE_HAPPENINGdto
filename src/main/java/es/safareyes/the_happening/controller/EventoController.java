package es.safareyes.the_happening.controller;

import es.safareyes.the_happening.dtos.request.ActualizarEventoRequestDTO;
import es.safareyes.the_happening.dtos.request.CrearEventoRequestDTO;
import es.safareyes.the_happening.dtos.response.EventoDetalleResponseDTO;
import es.safareyes.the_happening.dtos.response.EventoResumenResponseDTO;
import es.safareyes.the_happening.modelo.enums.EstadoEvento;
import es.safareyes.the_happening.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;

    @PostMapping
    public ResponseEntity<EventoDetalleResponseDTO> crear(
            @Valid @RequestBody CrearEventoRequestDTO dto,
            @RequestParam Long organizadorId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventoService.crear(dto, organizadorId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoDetalleResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEventoRequestDTO dto,
            @RequestParam Long usuarioId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        return ResponseEntity.ok(eventoService.actualizar(id, dto, usuarioId, esAdmin));
    }

    @PatchMapping("/{id}/publicar")
    public ResponseEntity<EventoDetalleResponseDTO> publicar(
            @PathVariable Long id,
            @RequestParam Long usuarioId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        return ResponseEntity.ok(eventoService.publicar(id, usuarioId, esAdmin));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EventoDetalleResponseDTO> cancelar(
            @PathVariable Long id,
            @RequestParam String motivo,
            @RequestParam Long usuarioId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        return ResponseEntity.ok(eventoService.cancelar(id, motivo, usuarioId, esAdmin));
    }

    @GetMapping("/calendario")
    public ResponseEntity obtenerCalendario(
            @RequestParam int mes,
            @RequestParam int anio) {
        return ResponseEntity.ok(eventoService.obtenerCalendario(mes, anio));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventoDetalleResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<EventoResumenResponseDTO>> buscar(
            @RequestParam(required = false) EstadoEvento estado,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long lugarId,
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                eventoService.buscar(estado, categoriaId, lugarId, cursoId, texto, desde, hasta, pageable)
        );
    }
}