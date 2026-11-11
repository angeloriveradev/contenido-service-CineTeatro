package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.genero.GeneroRequestDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.model.Genero;
import com.cine_teatro.contenidoservice.repository.GeneroRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GeneroServiceImplTest {

    @Mock
    private GeneroRepository generoRepository;

    @InjectMocks
    private GeneroServiceImpl generoService;

    @Test
    void crearGuardaGeneroNuevo() {
        GeneroRequestDTO request = new GeneroRequestDTO("Drama");
        when(generoRepository.existsByNombre("Drama")).thenReturn(false);
        when(generoRepository.save(any(Genero.class))).thenAnswer(invocation -> {
            Genero genero = invocation.getArgument(0);
            genero.setIdGenero(1);
            return genero;
        });

        GeneroResponseDTO response = generoService.crear(request);

        assertThat(response.idGenero()).isEqualTo(1);
        assertThat(response.nombre()).isEqualTo("Drama");
    }

    @Test
    void crearFallaSiElNombreYaExiste() {
        when(generoRepository.existsByNombre("Drama")).thenReturn(true);

        assertThatThrownBy(() -> generoService.crear(new GeneroRequestDTO("Drama")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un género con ese nombre");
        verify(generoRepository, never()).save(any());
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(generoRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(generoService.actualizar(99, new GeneroRequestDTO("Drama"))).isEmpty();
    }

    @Test
    void actualizarFallaSiElNombreYaExiste() {
        Genero existente = Genero.builder().idGenero(1).nombre("Drama").build();
        when(generoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(generoRepository.existsByNombreAndIdGeneroNot("Comedia", 1)).thenReturn(true);

        assertThatThrownBy(() -> generoService.actualizar(1, new GeneroRequestDTO("Comedia")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Ya existe un género con ese nombre");
        verify(generoRepository, never()).save(any());
    }

    @Test
    void eliminarRetornaFalsoSiNoExiste() {
        when(generoRepository.existsById(99)).thenReturn(false);

        assertThat(generoService.eliminar(99)).isFalse();
        verify(generoRepository, never()).deleteById(any());
    }

    @Test
    void eliminarBorraGeneroExistente() {
        when(generoRepository.existsById(1)).thenReturn(true);

        assertThat(generoService.eliminar(1)).isTrue();
        verify(generoRepository).deleteById(1);
    }
}
