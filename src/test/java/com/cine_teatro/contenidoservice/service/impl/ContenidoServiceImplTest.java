package com.cine_teatro.contenidoservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cine_teatro.contenidoservice.dto.contenido.ContenidoRequestDTO;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoResponseDTO;
import com.cine_teatro.contenidoservice.model.Contenido;
import com.cine_teatro.contenidoservice.model.Director;
import com.cine_teatro.contenidoservice.model.Formato;
import com.cine_teatro.contenidoservice.model.Genero;
import com.cine_teatro.contenidoservice.model.Reparto;
import com.cine_teatro.contenidoservice.repository.ContenidoRepository;
import com.cine_teatro.contenidoservice.repository.DirectorRepository;
import com.cine_teatro.contenidoservice.repository.FormatoRepository;
import com.cine_teatro.contenidoservice.repository.GeneroRepository;
import com.cine_teatro.contenidoservice.repository.RepartoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContenidoServiceImplTest {

    @Mock
    private ContenidoRepository contenidoRepository;

    @Mock
    private GeneroRepository generoRepository;

    @Mock
    private DirectorRepository directorRepository;

    @Mock
    private FormatoRepository formatoRepository;

    @Mock
    private RepartoRepository repartoRepository;

    @InjectMocks
    private ContenidoServiceImpl contenidoService;

    @Test
    void listarRetornaTodosLosContenidos() {
        when(contenidoRepository.findAll()).thenReturn(List.of(
                Contenido.builder().idContenido(1).titulo("titulo test").tipoContenido("pelicula")
                        .clasificacionEdad((short) 7).sinopsis("Sinopsis").posterUrl("poster.jpg").build(),
                Contenido.builder().idContenido(2).titulo("otro titulo").tipoContenido("obra_teatro")
                        .clasificacionEdad((short) 0).sinopsis("Sinopsis").posterUrl("poster.jpg").build()));

        List<ContenidoResponseDTO> response = contenidoService.listar();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).idContenido()).isEqualTo(1);
        assertThat(response.get(0).titulo()).isEqualTo("titulo test");
    }

    @Test
    void obtenerPorIdRetornaContenidoCuandoExiste() {
        when(contenidoRepository.findById(1)).thenReturn(Optional.of(
                Contenido.builder().idContenido(1).titulo("titulo test").tipoContenido("pelicula")
                        .clasificacionEdad((short) 7).sinopsis("Sinopsis").posterUrl("poster.jpg").build()));

        Optional<ContenidoResponseDTO> response = contenidoService.obtenerPorId(1);

        assertThat(response).isPresent();
        assertThat(response.get().titulo()).isEqualTo("titulo test");
    }

    @Test
    void obtenerPorIdRetornaVacioCuandoNoExiste() {
        when(contenidoRepository.findById(999)).thenReturn(Optional.empty());

        assertThat(contenidoService.obtenerPorId(999)).isEmpty();
    }

    @Test
    void crearAsignaRelacionesYActivo() {
        when(generoRepository.findAllById(Set.of(1))).thenReturn(List.of(
                Genero.builder().idGenero(1).nombre("Drama").build()));
        when(directorRepository.findAllById(Set.of(2))).thenReturn(List.of(
                Director.builder().idDirector(2).nombre("Ana").build()));
        when(formatoRepository.findAllById(Set.of(3))).thenReturn(List.of(
                Formato.builder().idFormato(3).tipoFormato("2D").build()));
        when(repartoRepository.findAllById(Set.of(4))).thenReturn(List.of(
                Reparto.builder().idActor(4).nombreActor("Luis").build()));
        when(contenidoRepository.save(any(Contenido.class))).thenAnswer(invocation -> {
            Contenido contenido = invocation.getArgument(0);
            contenido.setIdContenido(10);
            return contenido;
        });

        ContenidoResponseDTO response = contenidoService.crear(requestValido());

        assertThat(response.idContenido()).isEqualTo(10);
        assertThat(response.titulo()).isEqualTo("Título");
        assertThat(response.activo()).isTrue();
        assertThat(response.destacado()).isFalse();
        assertThat(response.valoracion()).isEqualByComparingTo(BigDecimal.valueOf(4.5));
        assertThat(response.generos()).hasSize(1);
        assertThat(response.directores()).hasSize(1);
        assertThat(response.formatos()).hasSize(1);
        assertThat(response.repartos()).hasSize(1);
    }

    @Test
    void crearFallaSiUnaRelacionNoExiste() {
        ContenidoRequestDTO request = new ContenidoRequestDTO(
                "Título", "pelicula", (short) 120, (short) 14, "Sinopsis", "poster.jpg", BigDecimal.valueOf(4.5),
                Set.of(99), Set.of(2), Set.of(3), Set.of(4));
        when(generoRepository.findAllById(Set.of(99))).thenReturn(List.of());

        assertThatThrownBy(() -> contenidoService.crear(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Uno o más géneros no existen");
        verify(contenidoRepository, never()).save(any());
    }

    @Test
    void crearFallaSiLaListaDeRelacionesEsNula() {
        ContenidoRequestDTO request = new ContenidoRequestDTO(
                "Título", "pelicula", (short) 120, (short) 14, "Sinopsis", "poster.jpg", BigDecimal.valueOf(4.5),
                null, Set.of(2), Set.of(3), Set.of(4));

        assertThatThrownBy(() -> contenidoService.crear(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("La lista de géneros es obligatoria");
        verify(contenidoRepository, never()).save(any());
    }

    @Test
    void crearConRelacionesVaciasDevuelveListasVacias() {
        when(contenidoRepository.save(any(Contenido.class))).thenAnswer(invocation -> {
            Contenido contenido = invocation.getArgument(0);
            contenido.setIdContenido(11);
            return contenido;
        });

        ContenidoRequestDTO request = new ContenidoRequestDTO(
                "titulo test", "pelicula", (short) 120, (short) 14, "Sinopsis", "poster.jpg",
                BigDecimal.valueOf(4.5), Set.of(), Set.of(), Set.of(), Set.of());

        ContenidoResponseDTO response = contenidoService.crear(request);

        // Con listas vacías no se consultan los catálogos y las relaciones quedan vacías
        assertThat(response.generos()).isEmpty();
        assertThat(response.directores()).isEmpty();
        assertThat(response.formatos()).isEmpty();
        assertThat(response.repartos()).isEmpty();
    }

    @Test
    void actualizarRetornaVacioSiNoExiste() {
        when(contenidoRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(contenidoService.actualizar(99, requestValido())).isEmpty();
    }

    @Test
    void actualizarModificaContenidoYRelaciones() {
        Contenido existente = Contenido.builder()
                .idContenido(5)
                .titulo("Anterior")
                .tipoContenido("obra_teatro")
                .clasificacionEdad((short) 7)
                .sinopsis("Anterior")
                .posterUrl("anterior.jpg")
                .build();
        when(contenidoRepository.findById(5)).thenReturn(Optional.of(existente));
        when(generoRepository.findAllById(Set.of(1))).thenReturn(List.of(
                Genero.builder().idGenero(1).nombre("Drama").build()));
        when(directorRepository.findAllById(Set.of(2))).thenReturn(List.of(
                Director.builder().idDirector(2).nombre("Ana").build()));
        when(formatoRepository.findAllById(Set.of(3))).thenReturn(List.of(
                Formato.builder().idFormato(3).tipoFormato("2D").build()));
        when(repartoRepository.findAllById(Set.of(4))).thenReturn(List.of(
                Reparto.builder().idActor(4).nombreActor("Luis").build()));
        when(contenidoRepository.save(existente)).thenReturn(existente);

        ContenidoResponseDTO response = contenidoService.actualizar(5, requestValido()).orElseThrow();

        assertThat(response.titulo()).isEqualTo("Título");
        assertThat(response.tipoContenido()).isEqualTo("pelicula");
        assertThat(response.generos()).hasSize(1);
    }

    @Test
    void cambiarActivoActualizaEstado() {
        Contenido existente = Contenido.builder()
                .idContenido(7)
                .titulo("Título")
                .tipoContenido("pelicula")
                .clasificacionEdad((short) 14)
                .sinopsis("Sinopsis")
                .posterUrl("poster.jpg")
                .activo(true)
                .build();
        when(contenidoRepository.findById(7)).thenReturn(Optional.of(existente));
        when(contenidoRepository.save(existente)).thenReturn(existente);

        ContenidoResponseDTO response = contenidoService.cambiarActivo(7, false).orElseThrow();

        assertThat(response.activo()).isFalse();
    }

    @Test
    void listarDestacadosRetornaContenidoActivoYDestacado() {
        Contenido destacado = Contenido.builder()
                .idContenido(3)
                .titulo("Destacado")
                .tipoContenido("pelicula")
                .clasificacionEdad((short) 14)
                .sinopsis("Sinopsis")
                .posterUrl("poster.jpg")
                .activo(true)
                .destacado(true)
                .build();
        when(contenidoRepository.findByActivoTrueAndDestacadoTrue()).thenReturn(List.of(destacado));

        List<ContenidoResponseDTO> response = contenidoService.listarDestacados();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).idContenido()).isEqualTo(3);
        assertThat(response.get(0).destacado()).isTrue();
    }

    @Test
    void cambiarDestacadoActualizaEstado() {
        Contenido existente = Contenido.builder()
                .idContenido(8)
                .titulo("Título")
                .tipoContenido("obra_teatro")
                .clasificacionEdad((short) 7)
                .sinopsis("Sinopsis")
                .posterUrl("poster.jpg")
                .activo(true)
                .destacado(false)
                .build();
        when(contenidoRepository.findById(8)).thenReturn(Optional.of(existente));
        when(contenidoRepository.save(existente)).thenReturn(existente);

        ContenidoResponseDTO response = contenidoService.cambiarDestacado(8, true).orElseThrow();

        assertThat(response.destacado()).isTrue();
    }

    private ContenidoRequestDTO requestValido() {
        return new ContenidoRequestDTO(
                "Título", "pelicula", (short) 120, (short) 14, "Sinopsis", "poster.jpg", BigDecimal.valueOf(4.5),
                Set.of(1), Set.of(2), Set.of(3), Set.of(4));
    }
}
