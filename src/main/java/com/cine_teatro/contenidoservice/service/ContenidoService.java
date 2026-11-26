package com.cine_teatro.contenidoservice.service;

import com.cine_teatro.contenidoservice.dto.contenido.ContenidoRequestDTO;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoResponseDTO;
import java.util.List;
import java.util.Optional;

public interface ContenidoService {

    List<ContenidoResponseDTO> listar();

    Optional<ContenidoResponseDTO> obtenerPorId(Integer id);

    ContenidoResponseDTO crear(ContenidoRequestDTO request);

    Optional<ContenidoResponseDTO> actualizar(Integer id, ContenidoRequestDTO request);

    Optional<ContenidoResponseDTO> cambiarActivo(Integer id, boolean activo);

    List<ContenidoResponseDTO> listarDestacados();

    Optional<ContenidoResponseDTO> cambiarDestacado(Integer id, boolean destacado);
}
