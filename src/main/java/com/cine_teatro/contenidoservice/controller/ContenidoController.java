package com.cine_teatro.contenidoservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoRequestDTO;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoResponseDTO;
import com.cine_teatro.contenidoservice.service.ContenidoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Contenido", description = "Catálogo, CRUD y destacados del carrusel")
@RestController
@RequestMapping("/api/v1/contenidos")
public class ContenidoController {

    private final ContenidoService contenidoService;

    public ContenidoController(ContenidoService contenidoService) {
        this.contenidoService = contenidoService;
    }

    @GetMapping
    @Operation(summary = "Lista el catálogo completo de contenidos (incluye inactivos)")
    public List<ContenidoResponseDTO> listar() {
        return contenidoService.listar();
    }

    @GetMapping("/destacados")
    @Operation(summary = "Contenido activo y destacado para el carrusel de inicio")
    public List<ContenidoResponseDTO> listarDestacados() {
        return contenidoService.listarDestacados();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un contenido por id (404 si no existe)")
    public ResponseEntity<ContenidoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.of(contenidoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crea una película u obra (queda activa)")
    public ResponseEntity<ContenidoResponseDTO> crear(@Valid @RequestBody ContenidoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contenidoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un contenido existente por id")
    public ResponseEntity<ContenidoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ContenidoRequestDTO request) {
        return ResponseEntity.of(contenidoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/activo")
    @Operation(summary = "Activa o desactiva un contenido (borrado lógico)")
    public ResponseEntity<ContenidoResponseDTO> cambiarActivo(
            @PathVariable Integer id,
            @RequestParam boolean activo) {
        return ResponseEntity.of(contenidoService.cambiarActivo(id, activo));
    }

    @PatchMapping("/{id}/destacado")
    @Operation(summary = "Marca o quita el destacado del carrusel")
    public ResponseEntity<ContenidoResponseDTO> cambiarDestacado(
            @PathVariable Integer id,
            @RequestParam boolean destacado) {
        return ResponseEntity.of(contenidoService.cambiarDestacado(id, destacado));
    }
}
