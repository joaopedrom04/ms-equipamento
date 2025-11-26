package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.exception.TotemException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.model.Totem;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.TotemRepository;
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
class TotemServiceTest {

    @Mock
    private TotemRepository totemRepository;

    @InjectMocks
    private TotemService totemService;

    @Test
    void deveIncluirTotemComSucesso() {
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Loc");
        input.setDescricao("Desc");
        Totem totemSalvo = new Totem(1L, "Loc", "Desc", new ArrayList<>());

        when(totemRepository.save(any(Totem.class))).thenReturn(totemSalvo);

        TotemOutputDTO output = totemService.incluirTotem(input);
        assertNotNull(output);
        assertEquals(1L, output.getId());
    }

    @Test
    void deveListarTotens() {
        when(totemRepository.findAll()).thenReturn(List.of(new Totem()));
        assertFalse(totemService.listarTotens().isEmpty());
    }

    @Test
    void deveBuscarPorId() {
        when(totemRepository.findById(1L)).thenReturn(Optional.of(new Totem()));
        assertNotNull(totemService.buscarTotemPorId(1L));
    }

    @Test
    void deveAlterarTotem() {
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("New");
        when(totemRepository.findById(1L)).thenReturn(Optional.of(new Totem()));
        when(totemRepository.save(any())).thenReturn(new Totem());
        assertNotNull(totemService.alterarTotem(1L, input));
    }

    @Test
    void deveExcluirTotemVazio() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        totemService.excluirTotem(1L);
        verify(totemRepository).deleteById(1L);
    }

    @Test
    void naoDeveExcluirTotemComTrancas() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        totem.getTrancas().add(new Tranca());

        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        assertThrows(TotemException.class, () -> totemService.excluirTotem(1L));
        verify(totemRepository, never()).deleteById(any());
    }

    @Test
    void deveListarTrancasDoTotem() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        totem.getTrancas().add(new Tranca());
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        assertEquals(1, totemService.listarTrancasDoTotem(1L).size());
    }

    @Test
    void deveListarBicicletasDoTotem() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());

        Tranca trancaComBike = new Tranca();
        trancaComBike.setBicicleta(new Bicicleta());

        Tranca trancaVazia = new Tranca();

        totem.getTrancas().add(trancaComBike);
        totem.getTrancas().add(trancaVazia);

        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        assertEquals(1, totemService.listarBicicletasDoTotem(1L).size());
    }
}