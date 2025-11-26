package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.IntegrarBicicletaDTO;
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
    private TrancaRepository trancaRepository; // Mock novo necessário!

    @InjectMocks
    private BicicletaService bicicletaService;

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
        assertEquals(1L, output.getId());
        verify(bicicletaRepository, times(1)).save(any(Bicicleta.class));
    }

    @Test
    public void deveIntegrarBicicletaNaRedeComSucesso() {
        // Arrange
        IntegrarBicicletaDTO input = new IntegrarBicicletaDTO();
        input.setIdTranca(10L);
        input.setIdBicicleta(1L);
        input.setIdFuncionario(100L);

        Bicicleta bicicleta = new Bicicleta(1L, "Caloi", "Ceci", 2024, "NOVA");
        Tranca tranca = new Tranca();
        tranca.setId(10L);
        tranca.setStatus("LIVRE"); // Tranca precisa estar livre

        when(bicicletaRepository.findById(1L)).thenReturn(Optional.of(bicicleta));
        when(trancaRepository.findById(10L)).thenReturn(Optional.of(tranca));

        // Act
        bicicletaService.integrarBicicletaNaRede(input);

        // Assert
        assertEquals("DISPONIVEL", bicicleta.getStatus()); // Bike deve ficar disponível
        assertEquals("OCUPADA", tranca.getStatus());       // Tranca deve ficar ocupada
        assertEquals(bicicleta, tranca.getBicicleta());    // Devem estar vinculados

        verify(bicicletaRepository, times(1)).save(bicicleta);
        verify(trancaRepository, times(1)).save(tranca);
    }

    // ... (Mantenha os outros testes de CRUD básicos que já existiam) ...
}