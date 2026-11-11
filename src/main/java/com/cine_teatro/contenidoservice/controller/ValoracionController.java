package com.cine_teatro.contenidoservice.controller;

import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionRequestDTO;
import com.cine_teatro.contenidoservice.dto.valoracion.ValoracionResponseDTO;
import com.cine_teatro.contenidoservice.service.ValoracionService;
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
@RequestMapping("/api/v1/valoraciones")
public class ValoracionController {

    private final ValoracionService valoracionService;

    public ValoracionController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    @GetMapping
    public List<ValoracionResponseDTO> listar() {
        return valoracionService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ValoracionResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(valoracionService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ValoracionResponseDTO> crear(@Valid @RequestBody ValoracionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(valoracionService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ValoracionResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ValoracionRequestDTO request) {
        return ResponseEntity.of(valoracionService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return valoracionService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
