package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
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

/**
 * Teste de Integração (focado no Controller).
 *
 * @WebMvcTest(BicicletaController.class): "Liga" apenas a camada Web (o Controller),
 * sem carregar o Service ou Repository real.
 *
 * @MockMvc: O "Postman FAKE" para fazer requisições HTTP de mentira.
 *
 * @MockBean: Cria um "Dublê" (Mock) do BicicletaService. Como o Controller
 * precisa do Service para funcionar, nós damos um Service de mentira para ele.
 */
@WebMvcTest(BicicletaController.class)
public class BicicletaControllerTest {

    @Autowired
    private MockMvc mockMvc; // O "Postman FAKE"

    @Autowired
    private ObjectMapper objectMapper; // Converte Objetos Java <-> JSON

    @MockBean
    private BicicletaService bicicletaService; // O "Dublê" do nosso Cérebro (Service)

    // --- DADOS DE TESTE ---
    private BicicletaInputDTO getBicicletaInputDTO() {
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("Caloi");
        input.setModelo("Ceci");
        input.setAno(1990);
        return input;
    }

    private BicicletaOutputDTO getBicicletaOutputDTO() {
        // (O DTO de saída não tem construtor vazio, então usamos o de Bicicleta)
        // (Para o teste, podemos só instanciar e setar os campos)
        BicicletaOutputDTO output = new BicicletaOutputDTO(new com.equipamento.ms_equipamento.model.Bicicleta(1L, "Caloi", "Ceci", 1990, "nova"));
        return output;
    }


    @Test
    public void deveIncluirBicicletaComSucesso() throws Exception {
        // --- 1. Arrange (Arrumar) ---
        BicicletaInputDTO input = getBicicletaInputDTO();
        BicicletaOutputDTO output = getBicicletaOutputDTO();

        // "O Roteiro do Dublê":
        // QUANDO (when) o bicicletaService.incluirBicicleta() for chamado...
        // ENTÃO (thenReturn) retorne o nosso DTO de saída fake.
        when(bicicletaService.incluirBicicleta(any(BicicletaInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert (Agir e Verificar) ---
        mockMvc.perform(post("/bicicleta") // Faz um POST para /bicicleta
                        .contentType(MediaType.APPLICATION_JSON) // Diz que estamos enviando JSON
                        .content(objectMapper.writeValueAsString(input))) // O JSON (corpo)
                .andExpect(status().isCreated()) // Espera o Status HTTP 201 (Created)
                .andExpect(jsonPath("$.id").value(1L)) // Espera que o JSON de resposta tenha id = 1
                .andExpect(jsonPath("$.marca").value("Caloi")); // Espera que o JSON tenha marca = Caloi
    }

    @Test
    public void deveListarTodasAsBicicletas() throws Exception {
        // --- 1. Arrange ---
        BicicletaOutputDTO output1 = getBicicletaOutputDTO();
        List<BicicletaOutputDTO> lista = List.of(output1);

        // "O Roteiro do Dublê": QUANDO o service.listarBicicletas() for chamado...
        when(bicicletaService.listarBicicletas()).thenReturn(lista);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/bicicleta")) // Faz um GET para /bicicleta
                .andExpect(status().isOk()) // Espera o Status HTTP 200 (OK)
                .andExpect(jsonPath("$[0].id").value(1L)) // Espera o primeiro item da lista
                .andExpect(jsonPath("$[0].marca").value("Caloi"));
    }

    @Test
    public void deveBuscarBicicletaPorIdComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        BicicletaOutputDTO output = getBicicletaOutputDTO();
        when(bicicletaService.buscarBicicletaPorId(idBuscado)).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/bicicleta/{id}", idBuscado)) // Faz um GET para /bicicleta/1
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idBuscado));
    }

    @Test
    public void deveRetornar404AoBuscarBicicletaIdInexistente() throws Exception {
        // --- 1. Arrange ---
        long idInexistente = 99L;

        // "O Roteiro do Dublê": QUANDO o service.buscarBicicletaPorId(99L) for chamado...
        // ENTÃO (thenThrow) lance a nossa exceção customizada (que tem o @ResponseStatus(404))
        when(bicicletaService.buscarBicicletaPorId(idInexistente))
                .thenThrow(new BicicletaException("Bicicleta não encontrada"));

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(get("/bicicleta/{id}", idInexistente)) // Faz um GET para /bicicleta/99
                .andExpect(status().isNotFound()); // Espera o Status HTTP 404 (Not Found)

        // ESTE TESTE COBRE A CLASSE BicicletaException!
    }

    @Test
    public void deveAlterarBicicletaComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;
        BicicletaInputDTO input = getBicicletaInputDTO(); // DTO de entrada
        BicicletaOutputDTO output = getBicicletaOutputDTO(); // DTO de saída

        // "O Roteiro do Dublê": QUANDO o service.alterarBicicleta(1L, ...) for chamado...
        when(bicicletaService.alterarBicicleta(eq(idExistente), any(BicicletaInputDTO.class))).thenReturn(output);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(put("/bicicleta/{id}", idExistente) // Faz um PUT para /bicicleta/1
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idExistente));
    }

    @Test
    public void deveExcluirBicicletaComSucesso() throws Exception {
        // --- 1. Arrange ---
        long idExistente = 1L;

        // "O Roteiro do Dublê": QUANDO o service.excluirBicicleta(1L) for chamado...
        // ENTÃO (doNothing) não faça nada (pois o método é void)
        doNothing().when(bicicletaService).excluirBicicleta(idExistente);

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(delete("/bicicleta/{id}", idExistente)) // Faz um DELETE para /bicicleta/1
                .andExpect(status().isNoContent()); // Espera o Status HTTP 204 (No Content)
    }
}