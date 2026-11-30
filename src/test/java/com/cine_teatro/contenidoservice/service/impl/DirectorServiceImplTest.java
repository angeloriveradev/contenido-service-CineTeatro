package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.director.DirectorRequestDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.model.Director;
import com.cine_teatro.contenidoservice.repository.DirectorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DirectorServiceImplTest {

    @Mock
    private DirectorRepository directorRepository;

    @InjectMocks
    private DirectorServiceImpl directorService;

    @Test
    void listarRetornaTodosLosDirectores() {
        when(directorRepository.findAll()).thenReturn(List.of(
                Director.builder().idDirector(1).nombre("director test").build(),
                Director.builder().idDirector(2).nombre("otro director").build()));

        List<DirectorResponseDTO> response = directorService.listar();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).idDirector()).isEqualTo(1);
        assertThat(response.get(0).nombre()).isEqualTo("director test");
    }

    @Test
    void obtenerPorIdRetornaDirectorCuandoExiste() {
        when(directorRepository.findById(1))
                .thenReturn(Optional.of(Director.builder().idDirector(1).nombre("director test").build()));

        Optional<DirectorResponseDTO> response = directorService.obtenerPorId(1);

        assertThat(response).isPresent();
        assertThat(response.get().nombre()).isEqualTo("director test");
    }

    @Test
    void obtenerPorIdRetornaVacioCuandoNoExiste() {
        when(directorRepository.findById(999)).thenReturn(Optional.empty());

        assertThat(directorService.obtenerPorId(999)).isEmpty();
    }

    @Test
    void crearGuardaDirectorNuevo() {
        when(directorRepository.existsByNombre("Ana")).thenReturn(false);
        when(directorRepository.save(any(Director.class))).thenAnswer(invocation -> {
            Director director = invocation.getArgument(0);
            director.setIdDirector(1);
            return director;
        });

        DirectorResponseDTO response = directorService.crear(new DirectorRequestDTO("Ana"));

        assertThat(response.idDirector()).isEqualTo(1);
        assertThat(response.nombre()).isEqualTo("Ana");
    }

    @Test
    void crearFallaSiElNombreYaExiste() {
        when(directorRepository.existsByNombre("Ana")).thenReturn(true);

        assertThatThrownBy(() -> directorService.crear(new DirectorRequestDTO("Ana")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un director con ese nombre");
        verify(directorRepository, never()).save(any());
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(directorRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(directorService.actualizar(99, new DirectorRequestDTO("Ana"))).isEmpty();
    }

    @Test
    void actualizarFallaSiElNombreYaExiste() {
        Director existente = Director.builder().idDirector(1).nombre("Ana").build();
        when(directorRepository.findById(1)).thenReturn(Optional.of(existente));
        when(directorRepository.existsByNombreAndIdDirectorNot("Luis", 1)).thenReturn(true);

        assertThatThrownBy(() -> directorService.actualizar(1, new DirectorRequestDTO("Luis")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un director con ese nombre");
        verify(directorRepository, never()).save(any());
    }

    @Test
    void actualizarModificaDirectorExistente() {
        Director existente = Director.builder().idDirector(1).nombre("director test").build();
        when(directorRepository.findById(1)).thenReturn(Optional.of(existente));
        when(directorRepository.existsByNombreAndIdDirectorNot("otro director", 1)).thenReturn(false);
        when(directorRepository.save(existente)).thenReturn(existente);

        DirectorResponseDTO response = directorService
                .actualizar(1, new DirectorRequestDTO("otro director"))
                .orElseThrow();

        // El director se actualiza con el nuevo nombre y se devuelve mapeado
        assertThat(response.idDirector()).isEqualTo(1);
        assertThat(response.nombre()).isEqualTo("otro director");
    }

    @Test
    void eliminarRetornaFalsoSiNoExiste() {
        when(directorRepository.existsById(99)).thenReturn(false);

        assertThat(directorService.eliminar(99)).isFalse();
        verify(directorRepository, never()).deleteById(any());
    }

    @Test
    void eliminarBorraDirectorExistente() {
        when(directorRepository.existsById(1)).thenReturn(true);

        assertThat(directorService.eliminar(1)).isTrue();
        verify(directorRepository).deleteById(1);
    }
}
