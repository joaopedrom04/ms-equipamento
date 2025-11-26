package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.IntegrarBicicletaDTO;
import com.equipamento.ms_equipamento.dto.RetirarBicicletaDTO;
import com.equipamento.ms_equipamento.exception.BicicletaException;
import com.equipamento.ms_equipamento.service.BicicletaService;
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

@WebMvcTest(BicicletaController.class)
public class BicicletaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BicicletaService bicicletaService;

    // --- DADOS DE TESTE ---
    private BicicletaInputDTO getBicicletaInputDTO() {
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("Caloi");
        input.setModelo("Ceci");
        input.setAno(1990);
        return input;
    }

    private BicicletaOutputDTO getBicicletaOutputDTO() {
        BicicletaOutputDTO output = new BicicletaOutputDTO(new com.equipamento.ms_equipamento.model.Bicicleta(1L, "Caloi", "Ceci", 1990, "NOVA"));
        return output;
    }

    @Test
    public void deveIncluirBicicletaComSucesso() throws Exception {
        BicicletaInputDTO input = getBicicletaInputDTO();
        BicicletaOutputDTO output = getBicicletaOutputDTO();

        when(bicicletaService.incluirBicicleta(any(BicicletaInputDTO.class))).thenReturn(output);

        mockMvc.perform(post("/bicicleta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    public void deveListarTodasAsBicicletas() throws Exception {
        BicicletaOutputDTO output1 = getBicicletaOutputDTO();
        List<BicicletaOutputDTO> lista = List.of(output1);

        when(bicicletaService.listarBicicletas()).thenReturn(lista);

        mockMvc.perform(get("/bicicleta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    public void deveBuscarBicicletaPorIdComSucesso() throws Exception {
        long idBuscado = 1L;
        BicicletaOutputDTO output = getBicicletaOutputDTO();
        when(bicicletaService.buscarBicicletaPorId(idBuscado)).thenReturn(output);

        mockMvc.perform(get("/bicicleta/{id}", idBuscado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idBuscado));
    }

    @Test
    public void deveAlterarBicicletaComSucesso() throws Exception {
        long idExistente = 1L;
        BicicletaInputDTO input = getBicicletaInputDTO();
        BicicletaOutputDTO output = getBicicletaOutputDTO();

        when(bicicletaService.alterarBicicleta(eq(idExistente), any(BicicletaInputDTO.class))).thenReturn(output);

        mockMvc.perform(put("/bicicleta/{id}", idExistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idExistente));
    }

    @Test
    public void deveExcluirBicicletaComSucesso() throws Exception {
        long idExistente = 1L;
        doNothing().when(bicicletaService).excluirBicicleta(idExistente);

        mockMvc.perform(delete("/bicicleta/{id}", idExistente))
                .andExpect(status().isNoContent());
    }

    // --- TESTES NOVOS (UC08 e UC09) ---

    @Test
    public void deveIntegrarBicicletaNaRede() throws Exception {
        IntegrarBicicletaDTO input = new IntegrarBicicletaDTO();
        input.setIdTranca(1L);
        input.setIdBicicleta(1L);
        input.setIdFuncionario(100L);

        doNothing().when(bicicletaService).integrarBicicletaNaRede(any(IntegrarBicicletaDTO.class));

        mockMvc.perform(post("/bicicleta/integrarNaRede")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk());
    }

    @Test
    public void deveRetirarBicicletaDaRede() throws Exception {
        RetirarBicicletaDTO input = new RetirarBicicletaDTO();
        input.setIdTranca(1L);
        input.setIdBicicleta(1L);
        input.setIdFuncionario(100L);
        input.setStatusAcaoReparador("EM_REPARO");

        doNothing().when(bicicletaService).retirarBicicletaDaRede(any(RetirarBicicletaDTO.class));

        mockMvc.perform(post("/bicicleta/retirarDaRede")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk());
    }
}