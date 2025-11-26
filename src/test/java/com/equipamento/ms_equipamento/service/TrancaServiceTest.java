package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.IntegrarTrancaDTO;
import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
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

    @Test
    public void deveIncluirTrancaComSucesso() {
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("X");
        input.setAnoDeFabricacao(2023);

        // CORREÇÃO: null, null no final
        Tranca trancaSalva = new Tranca(1L, "X", 2023, "NOVA", null, null);

        when(trancaRepository.save(any(Tranca.class))).thenReturn(trancaSalva);

        TrancaOutputDTO output = trancaService.incluirTranca(input);

        assertNotNull(output);
        assertEquals("NOVA", output.getStatus());
        verify(trancaRepository, times(1)).save(any(Tranca.class));
    }

    @Test
    public void deveIntegrarTrancaNaRedeComSucesso() {
        IntegrarTrancaDTO input = new IntegrarTrancaDTO();
        input.setIdTranca(1L);
        input.setIdTotem(1L);
        input.setIdFuncionario(100L);

        // CORREÇÃO: null, null no final
        Tranca tranca = new Tranca(1L, "X", 2023, "NOVA", null, null);
        // CORREÇÃO: new ArrayList<>() no final do Totem
        Totem totem = new Totem(1L, "Loc", "Desc", new ArrayList<>());

        when(trancaRepository.findById(1L)).thenReturn(Optional.of(tranca));
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        trancaService.integrarTrancaNaRede(input);

        assertEquals("LIVRE", tranca.getStatus());
        assertNotNull(tranca.getTotem());
        verify(trancaRepository, times(1)).save(tranca);
    }
}