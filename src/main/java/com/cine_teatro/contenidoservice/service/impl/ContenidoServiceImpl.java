package com.cine_teatro.contenidoservice.service.impl;

import com.cine_teatro.contenidoservice.dto.contenido.ContenidoMapper;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoRequestDTO;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoResponseDTO;
import com.cine_teatro.contenidoservice.model.Contenido;
import com.cine_teatro.contenidoservice.repository.ContenidoRepository;
import com.cine_teatro.contenidoservice.repository.DirectorRepository;
import com.cine_teatro.contenidoservice.repository.FormatoRepository;
import com.cine_teatro.contenidoservice.repository.GeneroRepository;
import com.cine_teatro.contenidoservice.repository.RepartoRepository;
import com.cine_teatro.contenidoservice.service.ContenidoService;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContenidoServiceImpl implements ContenidoService {

    private final ContenidoRepository contenidoRepository;
    private final GeneroRepository generoRepository;
    private final DirectorRepository directorRepository;
    private final FormatoRepository formatoRepository;
    private final RepartoRepository repartoRepository;

    public ContenidoServiceImpl(
            ContenidoRepository contenidoRepository,
            GeneroRepository generoRepository,
            DirectorRepository directorRepository,
            FormatoRepository formatoRepository,
            RepartoRepository repartoRepository) {
        this.contenidoRepository = contenidoRepository;
        this.generoRepository = generoRepository;
        this.directorRepository = directorRepository;
        this.formatoRepository = formatoRepository;
        this.repartoRepository = repartoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContenidoResponseDTO> listar() {
        return contenidoRepository.findAll().stream()
                .map(ContenidoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ContenidoResponseDTO> obtenerPorId(Integer id) {
        return contenidoRepository.findById(id).map(ContenidoMapper::toResponse);
    }

    @Override
    @Transactional
    public ContenidoResponseDTO crear(ContenidoRequestDTO request) {
        Contenido contenido = ContenidoMapper.toEntity(request);
        asignarRelaciones(contenido, request);
        contenido.setActivo(true);
        return ContenidoMapper.toResponse(contenidoRepository.save(contenido));
    }

    @Override
    @Transactional
    public Optional<ContenidoResponseDTO> actualizar(Integer id, ContenidoRequestDTO request) {
        return contenidoRepository.findById(id)
                .map(contenido -> {
                    ContenidoMapper.updateEntity(contenido, request);
                    asignarRelaciones(contenido, request);
                    return ContenidoMapper.toResponse(contenidoRepository.save(contenido));
                });
    }

    @Override
    @Transactional
    public Optional<ContenidoResponseDTO> cambiarActivo(Integer id, boolean activo) {
        return contenidoRepository.findById(id)
                .map(contenido -> {
                    contenido.setActivo(activo);
                    return ContenidoMapper.toResponse(contenidoRepository.save(contenido));
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContenidoResponseDTO> listarDestacados() {
        return contenidoRepository.findByActivoTrueAndDestacadoTrue().stream()
                .map(ContenidoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public Optional<ContenidoResponseDTO> cambiarDestacado(Integer id, boolean destacado) {
        return contenidoRepository.findById(id)
                .map(contenido -> {
                    contenido.setDestacado(destacado);
                    return ContenidoMapper.toResponse(contenidoRepository.save(contenido));
                });
    }

    private void asignarRelaciones(Contenido contenido, ContenidoRequestDTO request) {
        contenido.setGeneros(resolver(generoRepository, request.generoIds(), "géneros"));
        contenido.setDirectores(resolver(directorRepository, request.directorIds(), "directores"));
        contenido.setFormatos(resolver(formatoRepository, request.formatoIds(), "formatos"));
        contenido.setRepartos(resolver(repartoRepository, request.repartoIds(), "actores del reparto"));
    }

    private <T> Set<T> resolver(
            JpaRepository<T, Integer> repository,
            Set<Integer> ids,
            String nombreEntidad) {
        if (ids == null) {
            throw new IllegalArgumentException("La lista de " + nombreEntidad + " es obligatoria");
        }
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        List<T> encontrados = repository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new IllegalArgumentException("Uno o más " + nombreEntidad + " no existen");
        }
        return new HashSet<>(encontrados);
    }
}
