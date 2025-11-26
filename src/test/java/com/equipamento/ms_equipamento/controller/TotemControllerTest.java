package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TotemException;
import com.equipamento.ms_equipamento.model.Totem;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.service.TotemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TotemController.class)
class TotemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TotemService totemService;

    private TotemInputDTO getTotemInputDTO() {
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Rua A");
        input.setDescricao("Totem Teste");
        return input;
    }

    private TotemOutputDTO getTotemOutputDTO() {
        return new TotemOutputDTO(new Totem(1L, "Rua A", "Totem Teste", new ArrayList<>()));
    }

    @Test
    void deveIncluirTotemComSucesso() throws Exception {
        TotemInputDTO input = getTotemInputDTO();
        TotemOutputDTO output = getTotemOutputDTO();

        when(totemService.incluirTotem(any(TotemInputDTO.class))).thenReturn(output);

        mockMvc.perform(post("/totem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveListarTodosOsTotens() throws Exception {
        TotemOutputDTO output = getTotemOutputDTO();
        when(totemService.listarTotens()).thenReturn(List.of(output));

        mockMvc.perform(get("/totem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void deveListarTrancasDoTotem() throws Exception {
        TrancaOutputDTO trancaDTO = new TrancaOutputDTO(new Tranca(1L, "T1", 2023, "LIVRE", null, null));
        when(totemService.listarTrancasDoTotem(1L)).thenReturn(List.of(trancaDTO));

        mockMvc.perform(get("/totem/1/trancas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void deveListarBicicletasDoTotem() throws Exception {
        when(totemService.listarBicicletasDoTotem(1L)).thenReturn(List.of());

        mockMvc.perform(get("/totem/1/bicicletas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deveBuscarTotemPorIdComSucesso() throws Exception {
        TotemOutputDTO output = getTotemOutputDTO();
        when(totemService.buscarTotemPorId(1L)).thenReturn(output);

        mockMvc.perform(get("/totem/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveRetornar404AoBuscarTotemIdInexistente() throws Exception {
        when(totemService.buscarTotemPorId(99L)).thenThrow(new TotemException("Não encontrado"));

        mockMvc.perform(get("/totem/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAlterarTotemComSucesso() throws Exception {
        TotemInputDTO input = getTotemInputDTO();
        TotemOutputDTO output = getTotemOutputDTO();

        when(totemService.alterarTotem(eq(1L), any(TotemInputDTO.class))).thenReturn(output);

        mockMvc.perform(put("/totem/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveExcluirTotemComSucesso() throws Exception {
        doNothing().when(totemService).excluirTotem(1L);

        mockMvc.perform(delete("/totem/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornarErroAoExcluirTotemComTrancas() throws Exception {
        doThrow(new TotemException("Totem ocupado")).when(totemService).excluirTotem(1L);

        mockMvc.perform(delete("/totem/{id}", 1L))
                .andExpect(status().isNotFound());
    }
}