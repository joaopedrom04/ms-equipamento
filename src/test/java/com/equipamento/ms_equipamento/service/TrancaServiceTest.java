package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.IntegrarTrancaDTO;
import com.equipamento.ms_equipamento.dto.RetirarTrancaDTO;
import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.model.Totem;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import com.equipamento.ms_equipamento.repository.TotemRepository;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrancaServiceTest {

    @Mock
    private TrancaRepository trancaRepository;

    @Mock
    private TotemRepository totemRepository;

    @Mock
    private BicicletaRepository bicicletaRepository;

    @InjectMocks
    private TrancaService trancaService;

    // --- TESTES DE CRUD ---

    @Test
    public void deveIncluirTrancaComSucesso() {
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("X");
        input.setAnoDeFabricacao(2023);
        Tranca trancaSalva = new Tranca(1L, "X", 2023, "NOVA", null, null);

        when(trancaRepository.save(any(Tranca.class))).thenReturn(trancaSalva);

        TrancaOutputDTO output = trancaService.incluirTranca(input);
        assertNotNull(output);
        assertEquals("NOVA", output.getStatus());
    }

    @Test
    public void deveListarTrancas() {
        when(trancaRepository.findAll()).thenReturn(List.of(new Tranca()));
        assertFalse(trancaService.listarTrancas().isEmpty());
    }

    @Test
    public void deveBuscarTrancaPorId() {
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(new Tranca()));
        assertNotNull(trancaService.buscarTrancaPorId(1L));
    }

    @Test
    public void deveAlterarTranca() {
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("Y");
        input.setAnoDeFabricacao(2024);
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(new Tranca()));
        when(trancaRepository.save(any())).thenReturn(new Tranca());
        assertNotNull(trancaService.alterarTranca(1L, input));
    }

    @Test
    public void deveExcluirTranca() {
        Tranca tranca = new Tranca(); // Sem bicicleta
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        trancaService.excluirTranca(1L);
        verify(trancaRepository).deleteById(1L);
    }

    @Test
    public void naoDeveExcluirTrancaComBicicleta() {
        Tranca tranca = new Tranca();
        tranca.setBicicleta(new Bicicleta()); // Tem bicicleta
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));

        assertThrows(TrancaException.class, () -> trancaService.excluirTranca(1L));
    }

    // --- TESTES DE INTEGRAÇÃO (UC11) ---

    @Test
    public void deveIntegrarTrancaComSucesso() {
        IntegrarTrancaDTO input = new IntegrarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(1L);

        Tranca tranca = new Tranca();
        tranca.setStatus("NOVA");
        Totem totem = new Totem();

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        trancaService.integrarTrancaNaRede(input);

        assertEquals("LIVRE", tranca.getStatus());
        verify(trancaRepository).save(tranca);
    }

    @Test
    public void naoDeveIntegrarTrancaComStatusInvalido() {
        IntegrarTrancaDTO input = new IntegrarTrancaDTO();
        input.setIdTranca(1L);
        Tranca tranca = new Tranca();
        tranca.setStatus("LIVRE"); // Status já é LIVRE, não pode integrar

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));

        assertThrows(TrancaException.class, () -> trancaService.integrarTrancaNaRede(input));
    }

    @Test
    public void naoDeveIntegrarEmTotemInexistente() {
        IntegrarTrancaDTO input = new IntegrarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(99L);

        Tranca tranca = new Tranca();
        tranca.setStatus("NOVA");

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TrancaException.class, () -> trancaService.integrarTrancaNaRede(input));
    }

    // --- TESTES DE RETIRADA (UC12) ---

    @Test
    public void deveRetirarTrancaComSucesso() {
        RetirarTrancaDTO input = new RetirarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(1L);
        input.setStatusAcaoReparador("EM_REPARO");

        Totem totem = new Totem();
        totem.setId(1L);
        Tranca tranca = new Tranca();
        tranca.setTotem(totem); // Está no totem correto
        tranca.setBicicleta(null); // Está vazia

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        trancaService.retirarTrancaDaRede(input);

        assertEquals("EM_REPARO", tranca.getStatus());
        assertNull(tranca.getTotem());
    }

    @Test
    public void naoDeveRetirarTrancaDeOutroTotem() {
        RetirarTrancaDTO input = new RetirarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(1L);

        Totem totemSolicitado = new Totem();
        totemSolicitado.setId(1L);

        Totem totemDiferente = new Totem();
        totemDiferente.setId(2L);

        Tranca tranca = new Tranca();
        tranca.setTotem(totemDiferente); // Está no totem errado

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totemSolicitado));

        assertThrows(TrancaException.class, () -> trancaService.retirarTrancaDaRede(input));
    }

    @Test
    public void naoDeveRetirarTrancaComBicicleta() {
        RetirarTrancaDTO input = new RetirarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(1L);

        Totem totem = new Totem();
        totem.setId(1L);
        Tranca tranca = new Tranca();
        tranca.setTotem(totem);
        tranca.setBicicleta(new Bicicleta()); // Tem bicicleta!

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        assertThrows(TrancaException.class, () -> trancaService.retirarTrancaDaRede(input));
    }

    // --- TESTES DE TRANCAR/DESTRANCAR ---

    @Test
    public void deveTrancarComBicicleta() {
        Tranca tranca = new Tranca();
        Bicicleta bike = new Bicicleta();

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bike));
        when(trancaRepository.save(any())).thenReturn(tranca);

        trancaService.trancar(1L, 1L);

        assertEquals("OCUPADA", tranca.getStatus());
        assertNotNull(tranca.getBicicleta());
    }

    @Test
    public void deveDestrancarComBicicletaCorreta() {
        Tranca tranca = new Tranca();
        Bicicleta bike = new Bicicleta();
        bike.setId(1L);
        tranca.setBicicleta(bike);

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(trancaRepository.save(any())).thenReturn(tranca);

        trancaService.destrancar(1L, 1L);

        assertEquals("LIVRE", tranca.getStatus());
        assertNull(tranca.getBicicleta());
    }

    @Test
    public void deveAlterarStatusManual() {
        Tranca tranca = new Tranca();
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(trancaRepository.save(any())).thenReturn(tranca);

        trancaService.alterarStatus(1L, "APOSENTADA");
        assertEquals("APOSENTADA", tranca.getStatus());
    }

    @Test
    public void deveRetornarErroSeBicicletaNaoExisteNaTranca() {
        Tranca tranca = new Tranca(); // Sem bike
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        assertThrows(TrancaException.class, () -> trancaService.getBicicletaNaTranca(1L));
    }

    @Test
    public void deveRetornarBicicletaNaTranca() {
        Tranca tranca = new Tranca();
        tranca.setBicicleta(new Bicicleta());
        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        assertNotNull(trancaService.getBicicletaNaTranca(1L));
    }
}