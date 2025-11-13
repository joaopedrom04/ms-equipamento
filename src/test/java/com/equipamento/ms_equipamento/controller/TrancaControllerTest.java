package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException;
import com.equipamento.ms_equipamento.service.TrancaService;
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
 * Teste de Integração (focado no Controller) da Tranca (UC13).
 *
 * @WebMvcTest(TrancaController.class): "Liga" apenas a camada Web (o Controller) da Tranca.
 * @MockMvc: O "Postman FAKE" para fazer requisições HTTP de mentira.
 * @MockBean: Cria um "Dublê" (Mock) do TrancaService.
 */
@WebMvcTest(TrancaController.class)
public class TrancaControllerTest {

    @Autowired
    private MockMvc mockMvc; // O "Postman FAKE"

    @Autowired
    private ObjectMapper objectMapper; // Converte Objetos Java <-> JSON

    @MockBean
    private TrancaService trancaService; // O "Dublê" do Cérebro (Service)

    // --- DADOS DE TESTE ---
    private TrancaInputDTO getTrancaInputDTO() {
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("Modelo X");
        input.setAnoDeFabricacao(2023);
        return input;
    }

    private TrancaOutputDTO getTrancaOutputDTO() {
        TrancaOutputDTO output = new TrancaOutputDTO(new com.equipamento.ms_equipamento.model.Tranca(1L, "Modelo X", 2023, "nova"));
        return output;
    }


    @Test
    public void deveIncluirTrancaComSucesso() throws Exception {
        // --- 1. Arrange ---
        TrancaInputDTO input = getTrancaInputDTO();
        TrancaOutputDTO output = getTrancaOutputDTO();

        // "O Roteiro do Dublê":
        when(trancaService.incluirTranca(any(TrancaInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(post("/tranca") // Faz um POST para /tranca
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated()) // Espera o Status HTTP 201 (Created)
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.modelo").value("Modelo X"));
    }

    @Test
    public void deveListarTodasAsTrancas() throws Exception {
        // --- 1. Arrange ---
        TrancaOutputDTO output1 = getTrancaOutputDTO();
        List<TrancaOutputDTO> lista = List.of(output1);

        when(trancaService.listarTrancas()).thenReturn(lista);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/tranca")) // Faz um GET para /tranca
                .andExpect(status().isOk()) // Espera o Status HTTP 200 (OK)
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].modelo").value("Modelo X"));
    }

    @Test
    public void deveBuscarTrancaPorIdComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        TrancaOutputDTO output = getTrancaOutputDTO();
        when(trancaService.buscarTrancaPorId(idBuscado)).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/tranca/{id}", idBuscado)) // Faz um GET para /tranca/1
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idBuscado));
    }

    @Test
    public void deveRetornar404AoBuscarTrancaIdInexistente() throws Exception {
        // --- 1. Arrange ---
        long idInexistente = 99L;

        // "O Roteiro do Dublê": QUANDO o service.buscarTrancaPorId(99L) for chamado...
        // ENTÃO (thenThrow) lance a nossa exceção customizada (que tem o @ResponseStatus(404))
        when(trancaService.buscarTrancaPorId(idInexistente))
                .thenThrow(new TrancaException("Tranca não encontrada"));

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/tranca/{id}", idInexistente)) // Faz um GET para /tranca/99
                .andExpect(status().isNotFound()); // Espera o Status HTTP 404 (Not Found)

        // ESTE TESTE COBRE A CLASSE TrancaException!
    }

    @Test
    public void deveAlterarTrancaComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;
        TrancaInputDTO input = getTrancaInputDTO(); // DTO de entrada
        TrancaOutputDTO output = getTrancaOutputDTO(); // DTO de saída

        when(trancaService.alterarTranca(eq(idExistente), any(TrancaInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(put("/tranca/{id}", idExistente) // Faz um PUT para /tranca/1
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idExistente));
    }

    @Test
    public void deveExcluirTrancaComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;

        doNothing().when(trancaService).excluirTranca(idExistente);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(delete("/tranca/{id}", idExistente)) // Faz um DELETE para /tranca/1
                .andExpect(status().isNoContent()); // Espera o Status HTTP 204 (No Content)
    }
}