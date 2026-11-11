package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.genero.GeneroMapper;
import com.cine_teatro.contenidoservice.dto.genero.GeneroRequestDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.model.Genero;
import com.cine_teatro.contenidoservice.repository.GeneroRepository;
import com.cine_teatro.contenidoservice.service.GeneroService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeneroServiceImpl implements GeneroService {

    private final GeneroRepository generoRepository;

    public GeneroServiceImpl(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneroResponseDTO> listar() {
        return generoRepository.findAll().stream()
                .map(GeneroMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GeneroResponseDTO> obtenerPorId(Integer id) {
        return generoRepository.findById(id).map(GeneroMapper::toResponse);
    }

    @Override
    @Transactional
    public GeneroResponseDTO crear(GeneroRequestDTO request) {
        if (generoRepository.existsByNombre(request.nombre())) {
            throw new IllegalArgumentException("Ya existe un género con ese nombre");
        }
        Genero genero = GeneroMapper.toEntity(request);
        return GeneroMapper.toResponse(generoRepository.save(genero));
    }

    @Override
    @Transactional
    public Optional<GeneroResponseDTO> actualizar(Integer id, GeneroRequestDTO request) {
        return generoRepository.findById(id)
                .map(genero -> {
                    if (generoRepository.existsByNombreAndIdGeneroNot(request.nombre(), id)) {
                        throw new IllegalArgumentException("Ya existe un género con ese nombre");
                    }
                    GeneroMapper.updateEntity(genero, request);
                    return GeneroMapper.toResponse(generoRepository.save(genero));
                });
    }

    @Override
    @Transactional
    public boolean eliminar(Integer id) {
        if (!generoRepository.existsById(id)) {
            return false;
        }
        generoRepository.deleteById(id);
        return true;
    }
}
