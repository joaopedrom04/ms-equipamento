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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Teste Unitário do "Cérebro" (Service) do Totem (UC14).
 * Usamos Mockito para "fingir" ser o Repository.
 * Isso garante nossa cobertura de 80% do Sonar.
 */
@ExtendWith(MockitoExtension.class)
public class TotemServiceTest {

    @Mock
    private TotemRepository totemRepository; // O "Porteiro" FAKE (Dublê)

    @InjectMocks
    private TotemService totemService; // O "Cérebro" real, que estamos testando

    /**
     * Testa o "Caminho Feliz" do UC14 (Incluir).
     */
    @Test
    public void deveIncluirTotemComSucesso() {
        // --- 1. Arrange (Arrumar) ---
        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Rua A, 123");
        input.setDescricao("Totem da Praça");

        Totem totemSalvo = new Totem(1L, "Rua A, 123", "Totem da Praça");

        // "O Roteiro do Dublê":
        when(totemRepository.save(any(Totem.class))).thenReturn(totemSalvo);

        // --- 2. Act (Agir) ---
        TotemOutputDTO output = totemService.incluirTotem(input);

        // --- 3. Assert (Verificar) ---
        assertNotNull(output);
        assertEquals(1L, output.getId());
        assertEquals("Rua A, 123", output.getLocalizacao());
        verify(totemRepository, times(1)).save(any(Totem.class));
    }

    @Test
    public void deveListarTodosOsTotens() {
        // --- 1. Arrange ---
        List<Totem> totensNoBanco = List.of(
                new Totem(1L, "Rua A, 123", "Totem da Praça"),
                new Totem(2L, "Rua B, 456", "Totem do Parque")
        );
        when(totemRepository.findAll()).thenReturn(totensNoBanco);

        // --- 2. Act ---
        List<TotemOutputDTO> resultado = totemService.listarTotens();

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Rua A, 123", resultado.get(0).getLocalizacao());
        verify(totemRepository, times(1)).findAll();
    }

    @Test
    public void deveBuscarTotemPorIdComSucesso() {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        Totem totemNoBanco = new Totem(idBuscado, "Rua A, 123", "Totem da Praça");
        when(totemRepository.findById(idBuscado)).thenReturn(Optional.of(totemNoBanco));

        // --- 2. Act ---
        TotemOutputDTO resultado = totemService.buscarTotemPorId(idBuscado);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(idBuscado, resultado.getId());
        verify(totemRepository, times(1)).findById(idBuscado);
    }

    @Test
    public void deveLancarExcecaoAoBuscarTotemIdInexistente() {
        // --- 1. Arrange ---
        long idInexistente = 99L;
        when(totemRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // --- 2. Act & 3. Assert ---
        TotemException excecao = assertThrows(TotemException.class, () -> {
            totemService.buscarTotemPorId(idInexistente);
        });
        assertEquals("Totem não encontrado com o ID: " + idInexistente, excecao.getMessage());
        verify(totemRepository, times(1)).findById(idInexistente);
    }

    @Test
    public void deveAlterarTotemComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;

        TotemInputDTO input = new TotemInputDTO();
        input.setLocalizacao("Rua Nova, 789");
        input.setDescricao("Totem Novo");

        Totem totemAntigo = new Totem(idExistente, "Rua A, 123", "Totem da Praça");
        Totem totemAtualizado = new Totem(idExistente, "Rua Nova, 789", "Totem Novo");

        when(totemRepository.findById(idExistente)).thenReturn(Optional.of(totemAntigo));
        when(totemRepository.save(any(Totem.class))).thenReturn(totemAtualizado);

        // --- 2. Act ---
        TotemOutputDTO resultado = totemService.alterarTotem(idExistente, input);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals("Rua Nova, 789", resultado.getLocalizacao());
        verify(totemRepository, times(1)).findById(idExistente);
        verify(totemRepository, times(1)).save(any(Totem.class));
    }

    @Test
    public void deveExcluirTotemComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;
        Totem totemNoBanco = new Totem(idExistente, "Rua A, 123", "Totem da Praça");

        when(totemRepository.findById(idExistente)).thenReturn(Optional.of(totemNoBanco));
        doNothing().when(totemRepository).deleteById(idExistente);

        // --- 2. Act ---
        totemService.excluirTotem(idExistente);

        // --- 3. Assert ---
        verify(totemRepository, times(1)).findById(idExistente);
        verify(totemRepository, times(1)).deleteById(idExistente);
    }
}