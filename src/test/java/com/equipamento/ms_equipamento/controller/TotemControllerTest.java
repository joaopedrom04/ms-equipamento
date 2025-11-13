package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.exception.TotemException;
import com.equipamento.ms_equipamento.service.TotemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste de Integração (focado no Controller) do Totem (UC14).
 *
 * @WebMvcTest(TotemController.class): "Liga" apenas a camada Web (o Controller) do Totem.
 * @MockMvc: O "Postman FAKE" para fazer requisições HTTP de mentira.
 * @MockBean: Cria um "Dublê" (Mock) do TotemService.
 */
@WebMvcTest(TotemController.class)
public class TotemControllerTest {

    @Autowired
    private MockMvc mockMvc; // O "Postman FAKE"

    @Autowired
    private ObjectMapper objectMapper; // Converte Objetos Java <-> JSON

    @MockBean
    private TotemService totemService; // O "Dublê" do Cérebro (Service)

    // --- DADOS DE TESTE ---
    private TotemInputDTO getTotemInputDTO() {
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Rua A, 123");
        input.setDescricao("Totem da Praça");
        return input;
    }

    private TotemOutputDTO getTotemOutputDTO() {
        TotemOutputDTO output = new TotemOutputDTO(new com.equipamento.ms_equipamento.model.Totem(1L, "Rua A, 123", "Totem da Praça"));
        return output;
    }


    @Test
    public void deveIncluirTotemComSucesso() throws Exception {
        // --- 1. Arrange ---
        TotemInputDTO input = getTotemInputDTO();
        TotemOutputDTO output = getTotemOutputDTO();

        // "O Roteiro do Dublê":
        when(totemService.incluirTotem(any(TotemInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(post("/totem") // Faz um POST para /totem
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated()) // Espera o Status HTTP 201 (Created)
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.localizacao").value("Rua A, 123"));
    }

    @Test
    public void deveListarTodosOsTotens() throws Exception {
        // --- 1. Arrange ---
        TotemOutputDTO output1 = getTotemOutputDTO();
        List<TotemOutputDTO> lista = List.of(output1);

        when(totemService.listarTotens()).thenReturn(lista);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/totem")) // Faz um GET para /totem
                .andExpect(status().isOk()) // Espera o Status HTTP 200 (OK)
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].localizacao").value("Rua A, 123"));
    }

    @Test
    public void deveBuscarTotemPorIdComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        TotemOutputDTO output = getTotemOutputDTO();
        when(totemService.buscarTotemPorId(idBuscado)).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/totem/{id}", idBuscado)) // Faz um GET para /totem/1
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idBuscado));
    }

    @Test
    public void deveRetornar404AoBuscarTotemIdInexistente() throws Exception {
        // --- 1. Arrange ---
        long idInexistente = 99L;

        // "O Roteiro do Dublê": QUANDO o service.buscarTotemPorId(99L) for chamado...
        // ENTÃO (thenThrow) lance a nossa exceção customizada (que tem o @ResponseStatus(404))
        when(totemService.buscarTotemPorId(idInexistente))
                .thenThrow(new TotemException("Totem não encontrado"));

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/totem/{id}", idInexistente)) // Faz um GET para /totem/99
                .andExpect(status().isNotFound()); // Espera o Status HTTP 404 (Not Found)

        // ESTE TESTE COBRE A CLASSE TotemException!
    }

    @Test
    public void deveAlterarTotemComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;
        TotemInputDTO input = getTotemInputDTO(); // DTO de entrada
        TotemOutputDTO output = getTotemOutputDTO(); // DTO de saída

        when(totemService.alterarTotem(eq(idExistente), any(TotemInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(put("/totem/{id}", idExistente) // Faz um PUT para /totem/1
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idExistente));
    }

    @Test
    public void deveExcluirTotemComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;

        doNothing().when(totemService).excluirTotem(idExistente);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(delete("/totem/{id}", idExistente)) // Faz um DELETE para /totem/1
                .andExpect(status().isNoContent()); // Espera o Status HTTP 204 (No Content)
    }
}