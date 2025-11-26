package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.AcaoTrancaDTO;
import com.equipamento.ms_equipamento.dto.IntegrarTrancaDTO;
import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.service.TrancaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(TrancaController.class)
public class TrancaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrancaService trancaService;

    private TrancaInputDTO getTrancaInputDTO() {
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("Modelo X");
        input.setAnoDeFabricacao(2023);
        return input;
    }

    private TrancaOutputDTO getTrancaOutputDTO() {
        // CORREÇÃO: Construtor com 6 argumentos (null, null no final)
        return new TrancaOutputDTO(new Tranca(1L, "Modelo X", 2023, "NOVA", null, null));
    }

    @Test
    public void deveIncluirTrancaComSucesso() throws Exception {
        TrancaInputDTO input = getTrancaInputDTO();
        TrancaOutputDTO output = getTrancaOutputDTO();

        when(trancaService.incluirTranca(any(TrancaInputDTO.class))).thenReturn(output);

        mockMvc.perform(post("/tranca")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    public void deveIntegrarTrancaNaRede() throws Exception {
        IntegrarTrancaDTO input = new IntegrarTrancaDTO();
        input.setIdTotem(1L);
        input.setIdTranca(1L);
        input.setIdFuncionario(100L);

        doNothing().when(trancaService).integrarTrancaNaRede(any(IntegrarTrancaDTO.class));

        mockMvc.perform(post("/tranca/integrarNaRede")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk());
    }

    @Test
    public void deveTrancarComSucesso() throws Exception {
        AcaoTrancaDTO input = new AcaoTrancaDTO();
        input.setBicicleta(1L);
        TrancaOutputDTO output = getTrancaOutputDTO();
        output.setStatus("OCUPADA");

        when(trancaService.trancar(eq(1L), any())).thenReturn(output);

        mockMvc.perform(post("/tranca/1/trancar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk());
    }

    // ... (Mantenha ou adicione os outros testes CRUD se quiser) ...
}