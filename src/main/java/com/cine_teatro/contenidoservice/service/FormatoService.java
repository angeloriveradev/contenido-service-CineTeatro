package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.formato.FormatoRequestDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import java.util.List;
import java.util.Optional;

public interface FormatoService {

    List<FormatoResponseDTO> listar();

    Optional<FormatoResponseDTO> obtenerPorId(Integer id);

    FormatoResponseDTO crear(FormatoRequestDTO request);

    Optional<FormatoResponseDTO> actualizar(Integer id, FormatoRequestDTO request);

    boolean eliminar(Integer id);
}
