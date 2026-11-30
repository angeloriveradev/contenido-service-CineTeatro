package com.cine_teatro.contenidoservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cine_teatro.contenidoservice.dto.genero.GeneroRequestDTO;
import com.cine_teatro.contenidoservice.dto.genero.GeneroResponseDTO;
import com.cine_teatro.contenidoservice.exception.GlobalExceptionHandler;
import com.cine_teatro.contenidoservice.service.GeneroService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// Tests del controlador de géneros con MockMvc (códigos de estado y validaciones).
@ExtendWith(MockitoExtension.class)
class GeneroControllerTest {

    @Mock
    private GeneroService generoService;

    @InjectMocks
    private GeneroController generoController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(generoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private GeneroResponseDTO respuestaDePrueba() {
        return new GeneroResponseDTO(1, "Drama");
    }

    // Cuerpos JSON literales (sin depender de Jackson en los tests)
    private static final String JSON_GENERO = """
            { "nombre": "Drama" }""";

    private static final String JSON_INVALIDO = """
            { "nombre": "" }""";

    @Test
    void listarDevuelve200ConLaLista() throws Exception {
        when(generoService.listar()).thenReturn(List.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/generos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idGenero").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Drama"));
    }

    @Test
    void obtenerPorIdDevuelve200CuandoExiste() throws Exception {
        when(generoService.obtenerPorId(1)).thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(get("/api/v1/generos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Drama"));
    }

    @Test
    void obtenerPorIdDevuelve404CuandoNoExiste() throws Exception {
        when(generoService.obtenerPorId(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/generos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(generoService.crear(any(GeneroRequestDTO.class))).thenReturn(respuestaDePrueba());

        mockMvc.perform(post("/api/v1/generos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_GENERO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idGenero").value(1));

        verify(generoService).crear(any(GeneroRequestDTO.class));
    }

    @Test
    void crearDevuelve400ConNombreEnBlanco() throws Exception {
        mockMvc.perform(post("/api/v1/generos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_INVALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Error de validación"));
    }

    @Test
    void actualizarDevuelve200CuandoExiste() throws Exception {
        when(generoService.actualizar(any(), any(GeneroRequestDTO.class)))
                .thenReturn(Optional.of(respuestaDePrueba()));

        mockMvc.perform(put("/api/v1/generos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_GENERO))
                .andExpect(status().isOk());
    }

    @Test
    void actualizarDevuelve404CuandoNoExiste() throws Exception {
        when(generoService.actualizar(any(), any(GeneroRequestDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/generos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_GENERO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204CuandoExiste() throws Exception {
        when(generoService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/generos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarDevuelve404CuandoNoExiste() throws Exception {
        when(generoService.eliminar(999)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/generos/999"))
                .andExpect(status().isNotFound());
    }
}
