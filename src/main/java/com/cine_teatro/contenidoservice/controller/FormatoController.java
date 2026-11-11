package com.cine_teatro.contenidoservice.controller;

import com.cine_teatro.contenidoservice.dto.formato.FormatoRequestDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.service.FormatoService;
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
@RequestMapping("/api/v1/formatos")
public class FormatoController {

    private final FormatoService formatoService;

    public FormatoController(FormatoService formatoService) {
        this.formatoService = formatoService;
    }

    @GetMapping
    public List<FormatoResponseDTO> listar() {
        return formatoService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormatoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(formatoService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<FormatoResponseDTO> crear(@Valid @RequestBody FormatoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(formatoService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FormatoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody FormatoRequestDTO request) {
        return ResponseEntity.of(formatoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return formatoService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
