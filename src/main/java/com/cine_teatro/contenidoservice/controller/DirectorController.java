package com.cine_teatro.contenidoservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.cine_teatro.contenidoservice.dto.director.DirectorRequestDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.service.DirectorService;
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

@Tag(name = "Directores", description = "Catálogo de directores")
@RestController
@RequestMapping("/api/v1/directores")
public class DirectorController {

    private final DirectorService directorService;

    public DirectorController(DirectorService directorService) {
        this.directorService = directorService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los directores")
    public List<DirectorResponseDTO> listar() {
        return directorService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un director por id (404 si no existe)")
    public ResponseEntity<DirectorResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(directorService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crea un director")
    public ResponseEntity<DirectorResponseDTO> crear(@Valid @RequestBody DirectorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(directorService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un director por id")
    public ResponseEntity<DirectorResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody DirectorRequestDTO request) {
        return ResponseEntity.of(directorService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un director por id")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return directorService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
