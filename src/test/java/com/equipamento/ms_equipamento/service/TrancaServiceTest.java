package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException;
import com.equipamento.ms_equipamento.model.Tranca;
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

/**
 * Teste Unitário do "Cérebro" (Service) da Tranca (UC13).
 * Usamos Mockito para "fingir" ser o Repository.
 * Isso garante nossa cobertura de 80% do Sonar.
 */
@ExtendWith(MockitoExtension.class)
public class TrancaServiceTest {

    @Mock
    private TrancaRepository trancaRepository; // O "Porteiro" FAKE (Dublê)

    @InjectMocks
    private TrancaService trancaService; // O "Cérebro" real, que estamos testando

    /**
     * Testa o "Caminho Feliz" do UC13 (Incluir).
     */
    @Test
    public void deveIncluirTrancaComSucesso() {
        // --- 1. Arrange (Arrumar) ---
        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("Modelo X");
        input.setAnoDeFabricacao(2023);

        Tranca trancaSalva = new Tranca(1L, "Modelo X", 2023, "nova");

        // "O Roteiro do Dublê":
        when(trancaRepository.save(any(Tranca.class))).thenReturn(trancaSalva);

        // --- 2. Act (Agir) ---
        TrancaOutputDTO output = trancaService.incluirTranca(input);

        // --- 3. Assert (Verificar) ---
        assertNotNull(output);
        assertEquals(1L, output.getId());
        assertEquals("Modelo X", output.getModelo());
        assertEquals("nova", output.getStatus()); // Regra R1
        verify(trancaRepository, times(1)).save(any(Tranca.class));
    }

    @Test
    public void deveListarTodasAsTrancas() {
        // --- 1. Arrange ---
        List<Tranca> trancasNoBanco = List.of(
                new Tranca(1L, "Modelo X", 2023, "nova"),
                new Tranca(2L, "Modelo Y", 2022, "disponivel")
        );
        when(trancaRepository.findAll()).thenReturn(trancasNoBanco);

        // --- 2. Act ---
        List<TrancaOutputDTO> resultado = trancaService.listarTrancas();

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Modelo X", resultado.get(0).getModelo());
        verify(trancaRepository, times(1)).findAll();
    }

    @Test
    public void deveBuscarTrancaPorIdComSucesso() {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        Tranca trancaNoBanco = new Tranca(idBuscado, "Modelo X", 2023, "nova");
        when(trancaRepository.findById(idBuscado)).thenReturn(Optional.of(trancaNoBanco));

        // --- 2. Act ---
        TrancaOutputDTO resultado = trancaService.buscarTrancaPorId(idBuscado);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(idBuscado, resultado.getId());
        verify(trancaRepository, times(1)).findById(idBuscado);
    }

    @Test
    public void deveLancarExcecaoAoBuscarTrancaIdInexistente() {
        // --- 1. Arrange ---
        long idInexistente = 99L;
        when(trancaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // --- 2. Act & 3. Assert ---
        TrancaException excecao = assertThrows(TrancaException.class, () -> {
            trancaService.buscarTrancaPorId(idInexistente);
        });
        assertEquals("Tranca não encontrada com o ID: " + idInexistente, excecao.getMessage());
        verify(trancaRepository, times(1)).findById(idInexistente);
    }

    @Test
    public void deveAlterarTrancaComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;

        TrancaInputDTO input = new TrancaInputDTO();
        input.setModelo("Modelo Z");
        input.setAnoDeFabricacao(2024);

        Tranca trancaAntiga = new Tranca(idExistente, "Modelo X", 2023, "nova");
        Tranca trancaAtualizada = new Tranca(idExistente, "Modelo Z", 2024, "nova");

        when(trancaRepository.findById(idExistente)).thenReturn(Optional.of(trancaAntiga));
        when(trancaRepository.save(any(Tranca.class))).thenReturn(trancaAtualizada);

        // --- 2. Act ---
        TrancaOutputDTO resultado = trancaService.alterarTranca(idExistente, input);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals("Modelo Z", resultado.getModelo());
        assertEquals(2024, resultado.getAnoDeFabricacao());
        assertEquals("nova", resultado.getStatus()); // Regra R3 (não pode mudar)
        verify(trancaRepository, times(1)).findById(idExistente);
        verify(trancaRepository, times(1)).save(any(Tranca.class));
    }

    @Test
    public void deveExcluirTrancaComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;
        Tranca trancaNoBanco = new Tranca(idExistente, "Modelo X", 2023, "nova");

        when(trancaRepository.findById(idExistente)).thenReturn(Optional.of(trancaNoBanco));
        doNothing().when(trancaRepository).deleteById(idExistente);

        // --- 2. Act ---
        trancaService.excluirTranca(idExistente);

        // --- 3. Assert ---
        verify(trancaRepository, times(1)).findById(idExistente);
        verify(trancaRepository, times(1)).deleteById(idExistente);
    }
}