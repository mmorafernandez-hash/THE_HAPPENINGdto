package es.safareyes.the_happening.controller;

import es.safareyes.the_happening.dtos.request.CrearPublicacionRequestDTO;
import es.safareyes.the_happening.dtos.response.PublicacionResponseDTO;
import es.safareyes.the_happening.service.PublicacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eventos/{eventoId}/publicaciones")
@RequiredArgsConstructor
public class PublicacionController {

    private final PublicacionService publicacionService;

    @PostMapping
    public ResponseEntity<PublicacionResponseDTO> crear(
            @PathVariable Long eventoId,
            @Valid @RequestBody CrearPublicacionRequestDTO dto,
            @RequestParam Long usuarioId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(publicacionService.crear(eventoId, dto, usuarioId, esAdmin));
    }

    @GetMapping
    public ResponseEntity<List<PublicacionResponseDTO>> listarPorEvento(@PathVariable Long eventoId) {
        return ResponseEntity.ok(publicacionService.listarPorEvento(eventoId));
    }

    @DeleteMapping("/{publicacionId}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long eventoId,
            @PathVariable Long publicacionId,
            @RequestParam Long usuarioId,
            @RequestParam(defaultValue = "false") boolean esAdmin) {
        publicacionService.eliminar(eventoId, publicacionId, usuarioId, esAdmin);
        return ResponseEntity.noContent().build();
    }
}