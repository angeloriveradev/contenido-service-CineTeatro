package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.reparto.RepartoRequestDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import java.util.List;
import java.util.Optional;

public interface RepartoService {

    List<RepartoResponseDTO> listar();

    Optional<RepartoResponseDTO> obtenerPorId(Integer id);

    RepartoResponseDTO crear(RepartoRequestDTO request);

    Optional<RepartoResponseDTO> actualizar(Integer id, RepartoRequestDTO request);

    boolean eliminar(Integer id);
}
