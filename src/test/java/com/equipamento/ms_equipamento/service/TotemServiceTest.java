package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.exception.TotemException;
import com.equipamento.ms_equipamento.model.Totem;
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
public class TotemServiceTest {

    @Mock
    private TotemRepository totemRepository;

    @InjectMocks
    private TotemService totemService;

    @Test
    public void deveIncluirTotemComSucesso() {
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Praça");
        input.setDescricao("Desc");

        // CORREÇÃO: new ArrayList<>() no final
        Totem totemSalvo = new Totem(1L, "Praça", "Desc", new ArrayList<>());

        when(totemRepository.save(any(Totem.class))).thenReturn(totemSalvo);

        TotemOutputDTO output = totemService.incluirTotem(input);

        assertNotNull(output);
        assertEquals(1L, output.getId());
        verify(totemRepository, times(1)).save(any(Totem.class));
    }

    @Test
    public void deveListarTodosOsTotens() {
        List<Totem> totens = List.of(
                new Totem(1L, "A", "D", new ArrayList<>()),
                new Totem(2L, "B", "E", new ArrayList<>())
        );
        when(totemRepository.findAll()).thenReturn(totens);

        List<TotemOutputDTO> resultado = totemService.listarTotens();

        assertEquals(2, resultado.size());
    }

    @Test
    public void deveBuscarTotemPorId() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        TotemOutputDTO output = totemService.buscarTotemPorId(1L);
        assertEquals(1L, output.getId());
    }

    @Test
    public void deveExcluirTotemComSucesso() {
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));
        doNothing().when(totemRepository).deleteById(1L);

        totemService.excluirTotem(1L);

        verify(totemRepository, times(1)).deleteById(1L);
    }

    @Test
    public void naoDeveExcluirTotemComTrancas() {
        // Arrange: Totem com 1 tranca na lista
        Totem totem = new Totem(1L, "A", "D", new ArrayList<>());
        // Aqui simulamos adicionar uma tranca na lista (mesmo que seja null, só pra lista não estar vazia)
        totem.getTrancas().add(null);

        when(totemRepository.findById(1L)).thenReturn(Optional.of(totem));

        // Act & Assert
        assertThrows(TotemException.class, () -> totemService.excluirTotem(1L));
        verify(totemRepository, never()).deleteById(any());
    }
}