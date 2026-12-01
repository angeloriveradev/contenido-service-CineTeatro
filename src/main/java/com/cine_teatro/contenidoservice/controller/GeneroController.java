package com.cine_teatro.contenidoservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.cine_teatro.contenidoservice.dto.genero.GeneroRequestDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.service.GeneroService;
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

@Tag(name = "Géneros", description = "Catálogo de géneros")
@RestController
@RequestMapping("/api/v1/generos")
public class GeneroController {

    private final GeneroService generoService;

    public GeneroController(GeneroService generoService) {
        this.generoService = generoService;
    }

    @GetMapping
    @Operation(summary = "Lista los géneros")
    public List<GeneroResponseDTO> listar() {
        return generoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un género por id (404 si no existe)")
    public ResponseEntity<GeneroResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(generoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crea un género")
    public ResponseEntity<GeneroResponseDTO> crear(@Valid @RequestBody GeneroRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(generoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un género por id")
    public ResponseEntity<GeneroResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody GeneroRequestDTO request) {
        return ResponseEntity.of(generoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un género por id")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return generoService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
