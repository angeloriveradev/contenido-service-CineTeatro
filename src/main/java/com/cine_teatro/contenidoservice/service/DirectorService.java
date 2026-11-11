package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.director.DirectorRequestDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import java.util.List;
import java.util.Optional;

public interface DirectorService {

    List<DirectorResponseDTO> listar();

    Optional<DirectorResponseDTO> obtenerPorId(Integer id);

    DirectorResponseDTO crear(DirectorRequestDTO request);

    Optional<DirectorResponseDTO> actualizar(Integer id, DirectorRequestDTO request);

    boolean eliminar(Integer id);
}
