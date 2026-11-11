package com.cine_teatro.contenidoservice.controller;

import com.cine_teatro.contenidoservice.dto.reparto.RepartoRequestDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import com.cine_teatro.contenidoservice.service.RepartoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/repartos")
public class RepartoController {

    private final RepartoService repartoService;

    public RepartoController(RepartoService repartoService) {
        this.repartoService = repartoService;
    }

    @GetMapping
    public List<RepartoResponseDTO> listar() {
        return repartoService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepartoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(repartoService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<RepartoResponseDTO> crear(@Valid @RequestBody RepartoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repartoService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepartoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody RepartoRequestDTO request) {
        return ResponseEntity.of(repartoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return repartoService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
