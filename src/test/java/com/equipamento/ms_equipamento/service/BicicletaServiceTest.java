package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.IntegrarBicicletaDTO;
import com.equipamento.ms_equipamento.dto.RetirarBicicletaDTO;
import com.equipamento.ms_equipamento.exception.BicicletaException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BicicletaServiceTest {

    @Mock
    private BicicletaRepository bicicletaRepository;

    @Mock
    private TrancaRepository trancaRepository;

    @InjectMocks
    private BicicletaService bicicletaService;

    // --- CRUD BÁSICO ---

    @Test
    public void deveIncluirBicicletaComSucesso() {
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("Caloi");
        input.setModelo("Ceci");
        input.setAno(1990);

        Bicicleta bicicletaSalva = new Bicicleta(1L, "Caloi", "Ceci", 1990, "NOVA");

        when(bicicletaRepository.save(any(Bicicleta.class))).thenReturn(bicicletaSalva);

        BicicletaOutputDTO output = bicicletaService.incluirBicicleta(input);

        assertNotNull(output);
        assertEquals("NOVA", output.getStatus());
        verify(bicicletaRepository).save(any(Bicicleta.class));
    }

    @Test
    public void deveListarBicicletas() {
        when(bicicletaRepository.findAll()).thenReturn(List.of(new Bicicleta()));
        assertFalse(bicicletaService.listarBicicletas().isEmpty());
    }

    @Test
    public void deveBuscarBicicletaPorId() {
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(new Bicicleta()));
        assertNotNull(bicicletaService.buscarBicicletaPorId(1L));
    }

    @Test
    public void deveLancarErroAoBuscarInexistente() {
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BicicletaException.class, () -> bicicletaService.buscarBicicletaPorId(1L));
    }

    @Test
    public void deveAlterarBicicleta() {
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("K");
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(new Bicicleta()));
        when(bicicletaRepository.save(any())).thenReturn(new Bicicleta());

        assertNotNull(bicicletaService.alterarBicicleta(1L, input));
    }

    @Test
    public void deveExcluirBicicleta() {
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(new Bicicleta()));
        bicicletaService.excluirBicicleta(1L);
        verify(bicicletaRepository).deleteById(1L);
    }

    // --- UC08: INTEGRAR NA REDE (Happy & Sad Paths) ---

    @Test
    public void deveIntegrarBicicletaComSucesso() {
        IntegrarBicicletaDTO input = new IntegrarBicicletaDTO();
        input.setIdBicicleta(1L);
        input.setIdTranca(10L);
        input.setIdFuncionario(100L);

        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setStatus("NOVA");
        Tranca tranca = new Tranca();
        tranca.setStatus("LIVRE");

        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));
        when(trancaRepository.findById(10L)).thenReturn(Optional.of(tranca));

        bicicletaService.integrarBicicletaNaRede(input);

        assertEquals("DISPONIVEL", bicicleta.getStatus());
        assertEquals("OCUPADA", tranca.getStatus());
        verify(bicicletaRepository).save(bicicleta);
        verify(trancaRepository).save(tranca);
    }

    @Test
    public void naoDeveIntegrarBicicletaComStatusInvalido() {
        IntegrarBicicletaDTO input = new IntegrarBicicletaDTO();
        input.setIdBicicleta(1L);

        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setStatus("APOSENTADA"); // Status inválido pra integrar

        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));

        assertThrows(BicicletaException.class, () -> bicicletaService.integrarBicicletaNaRede(input));
    }

    @Test
    public void naoDeveIntegrarEmTrancaOcupada() {
        IntegrarBicicletaDTO input = new IntegrarBicicletaDTO();
        input.setIdBicicleta(1L);
        input.setIdTranca(10L);

        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setStatus("NOVA");
        Tranca tranca = new Tranca();
        tranca.setStatus("OCUPADA"); // Tranca já tem bike

        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));
        when(trancaRepository.findById(10L)).thenReturn(Optional.of(tranca));

        assertThrows(BicicletaException.class, () -> bicicletaService.integrarBicicletaNaRede(input));
    }

    // --- UC09: RETIRAR DA REDE (Happy & Sad Paths) ---

    @Test
    public void deveRetirarBicicletaComSucesso() {
        RetirarBicicletaDTO input = new RetirarBicicletaDTO();
        input.setIdTranca(10L);
        input.setIdBicicleta(1L);
        input.setStatusAcaoReparador("EM_REPARO");

        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setId(1L);
        Tranca tranca = new Tranca();
        tranca.setBicicleta(bicicleta); // Bike está presa aqui

        when(trancaRepository.findById(10L)).thenReturn(Optional.of(tranca));
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));

        bicicletaService.retirarBicicletaDaRede(input);

        assertNull(tranca.getBicicleta());
        assertEquals("LIVRE", tranca.getStatus());
        assertEquals("EM_REPARO", bicicleta.getStatus());
    }

    @Test
    public void naoDeveRetirarBicicletaSeNaoEstiverNaTranca() {
        RetirarBicicletaDTO input = new RetirarBicicletaDTO();
        input.setIdTranca(10L);
        input.setIdBicicleta(1L);

        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setId(1L);
        Tranca tranca = new Tranca();
        tranca.setBicicleta(null); // Tranca vazia

        when(trancaRepository.findById(10L)).thenReturn(Optional.of(tranca));
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));

        assertThrows(BicicletaException.class, () -> bicicletaService.retirarBicicletaDaRede(input));
    }

    @Test
    public void deveAlterarStatusManual() {
        Bicicleta bike = new Bicicleta();
        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bike));
        when(bicicletaRepository.save(any())).thenReturn(bike);

        bicicletaService.alterarStatus(1L, "NOVA");
        assertEquals("NOVA", bike.getStatus());
    }
}