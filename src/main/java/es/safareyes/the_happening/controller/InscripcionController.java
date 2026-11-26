package es.safareyes.the_happening.controller;

import es.safareyes.the_happening.dtos.request.InscripcionRequestDTO;
import es.safareyes.the_happening.dtos.response.InscripcionResponseDTO;
import es.safareyes.the_happening.service.InscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InscripcionController {

    private final InscripcionService inscripcionService;

    @PostMapping("/eventos/{eventoId}/inscripciones")
    public ResponseEntity<InscripcionResponseDTO> inscribir(
            @PathVariable Long eventoId,
            @RequestParam Long usuarioId,
            @Valid @RequestBody InscripcionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inscripcionService.inscribir(eventoId, usuarioId, dto));
    }

    @DeleteMapping("/eventos/{eventoId}/inscripciones")
    public ResponseEntity<Void> cancelarInscripcion(
            @PathVariable Long eventoId,
            @RequestParam Long usuarioId) {
        inscripcionService.cancelarInscripcion(eventoId, usuarioId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/eventos/{eventoId}/inscripciones/{inscripcionId}/asistencia")
    public ResponseEntity<InscripcionResponseDTO> registrarAsistencia(
            @PathVariable Long eventoId,
            @PathVariable Long inscripcionId,
            @RequestParam boolean asistio,
            @RequestParam Long usuarioSolicitanteId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        return ResponseEntity.ok(
                inscripcionService.registrarAsistencia(eventoId, inscripcionId, asistio, usuarioSolicitanteId, esAdmin)
        );
    }

    @GetMapping("/eventos/{eventoId}/inscripciones")
    public ResponseEntity<Page<InscripcionResponseDTO>> listarPorEvento(
            @PathVariable Long eventoId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(inscripcionService.listarPorEvento(eventoId, pageable));
    }

    @GetMapping("/inscripciones/mis-inscripciones")
    public ResponseEntity<List<InscripcionResponseDTO>> listarMisInscripciones(
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(inscripcionService.listarMisInscripciones(usuarioId));
    }
}