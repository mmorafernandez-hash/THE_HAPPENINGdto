package es.safareyes.the_happening.controller;

import es.safareyes.the_happening.dtos.response.LugarResponseDTO;
import es.safareyes.the_happening.service.LugarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lugares")
@RequiredArgsConstructor
public class LugarController {

    private final LugarService lugarService;

    @GetMapping
    public ResponseEntity<List<LugarResponseDTO>> listarTodos() {
        return ResponseEntity.ok(lugarService.listarTodos());
    }
}