package es.safareyes.the_happening.controller;

import es.safareyes.the_happening.dtos.response.NotificacionResponseDTO;
import es.safareyes.the_happening.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public ResponseEntity<Page<NotificacionResponseDTO>> listarPorUsuario(
            @RequestParam Long usuarioId,
            @RequestParam(required = false) Boolean leida,
            @PageableDefault(size = 15) Pageable pageable) {
        return ResponseEntity.ok(notificacionService.listarPorUsuario(usuarioId, leida, pageable));
    }

    @GetMapping("/no-leidas/contador")
    public ResponseEntity<?> contarNoLeidas(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(Map.of("noLeidas", notificacionService.contarNoLeidas(usuarioId)));
    }

    @PatchMapping("/{id}/leer")
    public ResponseEntity<NotificacionResponseDTO> marcarComoLeida(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        return ResponseEntity.ok(notificacionService.marcarComoLeida(id, usuarioId));
    }
}