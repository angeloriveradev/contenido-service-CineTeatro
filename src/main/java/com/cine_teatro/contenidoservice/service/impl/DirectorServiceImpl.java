package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.director.DirectorMapper;
import com.cine_teatro.contenidoservice.dto.director.DirectorRequestDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.model.Director;
import com.cine_teatro.contenidoservice.repository.DirectorRepository;
import com.cine_teatro.contenidoservice.service.DirectorService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DirectorServiceImpl implements DirectorService {

    private final DirectorRepository directorRepository;

    public DirectorServiceImpl(DirectorRepository directorRepository) {
        this.directorRepository = directorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectorResponseDTO> listar() {
        return directorRepository.findAll().stream()
                .map(DirectorMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DirectorResponseDTO> obtenerPorId(Integer id) {
        return directorRepository.findById(id).map(DirectorMapper::toResponse);
    }

    @Override
    @Transactional
    public DirectorResponseDTO crear(DirectorRequestDTO request) {
        if (directorRepository.existsByNombre(request.nombre())) {
            throw new IllegalArgumentException("Ya existe un director con ese nombre");
        }
        Director director = DirectorMapper.toEntity(request);
        return DirectorMapper.toResponse(directorRepository.save(director));
    }

    @Override
    @Transactional
    public Optional<DirectorResponseDTO> actualizar(Integer id, DirectorRequestDTO request) {
        return directorRepository.findById(id)
                .map(director -> {
                    if (directorRepository.existsByNombreAndIdDirectorNot(request.nombre(), id)) {
                        throw new IllegalArgumentException("Ya existe un director con ese nombre");
                    }
                    DirectorMapper.updateEntity(director, request);
                    return DirectorMapper.toResponse(directorRepository.save(director));
                });
    }

    @Override
    @Transactional
    public boolean eliminar(Integer id) {
        if (!directorRepository.existsById(id)) {
            return false;
        }
        directorRepository.deleteById(id);
        return true;
    }
}
