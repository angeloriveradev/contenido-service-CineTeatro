package com.cine_teatro.contenidoservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cine_teatro.contenidoservice.dto.contenido.ContenidoRequestDTO;
import com.cine_teatro.contenidoservice.dto.contenido.ContenidoResponseDTO;
import com.cine_teatro.contenidoservice.dto.director.DirectorResponseDTO;
import com.cine_teatro.contenidoservice.dto.formato.FormatoResponseDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.dto.reparto.RepartoResponseDTO;
import com.cine_teatro.contenidoservice.exception.GlobalExceptionHandler;
import com.cine_teatro.contenidoservice.service.ContenidoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// Tests del controlador de contenido con MockMvc: se comprueban códigos de
// estado, cuerpo JSON y validaciones, simulando el service con Mockito.
@ExtendWith(MockitoExtension.class)
class ContenidoControllerTest {

    @Mock
    private ContenidoService contenidoService;

    @InjectMocks
    private ContenidoController contenidoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // MockMvc standalone: sin contexto Spring, con el manejador de errores incluido
        mockMvc = MockMvcBuilders.standaloneSetup(contenidoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ContenidoResponseDTO contenidoDePrueba() {
        return new ContenidoResponseDTO(
                3, "titulo test", "pelicula", (short) 165, (short) 7,
                "Una sinopsis de prueba.", "https://example.com/poster.jpg",
                true, true, new BigDecimal("4.6"),
                Set.of(new GeneroResponseDTO(1, "Drama")),
                Set.of(new DirectorResponseDTO(1, "director test")),
                Set.of(new FormatoResponseDTO(1, "2D")),
                Set.of(new RepartoResponseDTO(1, "actor test")));
    }

    // Cuerpo JSON válido de ContenidoRequestDTO (se escribe literal para no depender de Jackson)
    private static final String REQUEST_JSON = """
            {
              "titulo": "titulo test",
              "tipoContenido": "pelicula",
              "duracionMinutos": 120,
              "clasificacionEdad": 14,
              "sinopsis": "Sinopsis de prueba.",
              "posterUrl": "https://example.com/poster.jpg",
              "valoracion": 4.5,
              "generoIds": [1],
              "directorIds": [1],
              "formatoIds": [1],
              "repartoIds": [1]
            }""";

    // Título en blanco, tipo fuera del patrón y relaciones nulas: falla la validación
    private static final String REQUEST_INVALIDO_JSON = """
            {
              "titulo": "",
              "tipoContenido": "desconocido",
              "duracionMinutos": 120,
              "clasificacionEdad": 14,
              "sinopsis": "Sinopsis de prueba.",
              "posterUrl": "https://example.com/poster.jpg",
              "valoracion": 4.5,
              "generoIds": null,
              "directorIds": [1],
              "formatoIds": [1],
              "repartoIds": [1]
            }""";

    @Test
    void listarDevuelve200ConLaLista() throws Exception {
        when(contenidoService.listar()).thenReturn(List.of(contenidoDePrueba()));

        mockMvc.perform(get("/api/v1/contenidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idContenido").value(3))
                .andExpect(jsonPath("$[0].titulo").value("titulo test"))
                .andExpect(jsonPath("$[0].valoracion").value(4.6));
    }

    @Test
    void listarDestacadosDevuelve200() throws Exception {
        when(contenidoService.listarDestacados()).thenReturn(List.of(contenidoDePrueba()));

        mockMvc.perform(get("/api/v1/contenidos/destacados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destacado").value(true));
    }

    @Test
    void obtenerPorIdDevuelve200CuandoExiste() throws Exception {
        when(contenidoService.obtenerPorId(3)).thenReturn(Optional.of(contenidoDePrueba()));

        mockMvc.perform(get("/api/v1/contenidos/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("titulo test"));
    }

    @Test
    void obtenerPorIdDevuelve404CuandoNoExiste() throws Exception {
        when(contenidoService.obtenerPorId(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/contenidos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearDevuelve201ConElContenidoCreado() throws Exception {
        when(contenidoService.crear(any(ContenidoRequestDTO.class))).thenReturn(contenidoDePrueba());

        mockMvc.perform(post("/api/v1/contenidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idContenido").value(3))
                .andExpect(jsonPath("$.titulo").value("titulo test"));

        verify(contenidoService).crear(any(ContenidoRequestDTO.class));
    }

    @Test
    void crearDevuelve400ConDatosInvalidos() throws Exception {
        // Título en blanco, tipo fuera del patrón y relaciones nulas: debe fallar la validación
        mockMvc.perform(post("/api/v1/contenidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_INVALIDO_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void crearDevuelve400ConJsonMalFormado() throws Exception {
        mockMvc.perform(post("/api/v1/contenidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Solicitud inválida"));
    }

    @Test
    void actualizarDevuelve200CuandoExiste() throws Exception {
        when(contenidoService.actualizar(any(), any(ContenidoRequestDTO.class)))
                .thenReturn(Optional.of(contenidoDePrueba()));

        mockMvc.perform(put("/api/v1/contenidos/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContenido").value(3));
    }

    @Test
    void actualizarDevuelve404CuandoNoExiste() throws Exception {
        when(contenidoService.actualizar(any(), any(ContenidoRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/contenidos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void cambiarActivoDevuelve200() throws Exception {
        when(contenidoService.cambiarActivo(3, false)).thenReturn(Optional.of(contenidoDePrueba()));

        mockMvc.perform(patch("/api/v1/contenidos/3/activo").param("activo", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void cambiarActivoDevuelve404CuandoNoExiste() throws Exception {
        when(contenidoService.cambiarActivo(999, true)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/v1/contenidos/999/activo").param("activo", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cambiarDestacadoDevuelve200() throws Exception {
        when(contenidoService.cambiarDestacado(3, true)).thenReturn(Optional.of(contenidoDePrueba()));

        mockMvc.perform(patch("/api/v1/contenidos/3/destacado").param("destacado", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destacado").value(true));
    }

    @Test
    void cambiarDestacadoDevuelve404CuandoNoExiste() throws Exception {
        when(contenidoService.cambiarDestacado(999, false)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/v1/contenidos/999/destacado").param("destacado", "false"))
                .andExpect(status().isNotFound());
    }
}
