package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.genero.GeneroRequestDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import java.util.List;
import java.util.Optional;

public interface GeneroService {

    List<GeneroResponseDTO> listar();

    Optional<GeneroResponseDTO> obtenerPorId(Integer id);

    GeneroResponseDTO crear(GeneroRequestDTO request);

    Optional<GeneroResponseDTO> actualizar(Integer id, GeneroRequestDTO request);

    boolean eliminar(Integer id);
}
