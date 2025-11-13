package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.exception.BicicletaException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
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
 * Teste Unitário do "Cérebro" (Service).
 * Usamos Mockito para "fingir" ser o Repository.
 * Isso garante nossa cobertura de 80% do Sonar.
 */
@ExtendWith(MockitoExtension.class)
public class BicicletaServiceTest {

    @Mock
    private BicicletaRepository bicicletaRepository; // O "Porteiro" FAKE (Dublê)

    @InjectMocks
    private BicicletaService bicicletaService; // O "Cérebro" real, que estamos testando

    /**
     * Testa o "Caminho Feliz" do UC10.
     */
    @Test
    public void deveIncluirBicicletaComSucesso() {
        // --- 1. Arrange (Arrumar / "Dado que...") ---

        // O "formulário" que o usuário enviaria
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("Caloi");
        input.setModelo("Ceci");
        input.setAno(1990);

        // A entidade que "fingimos" que o banco salvou
        Bicicleta bicicletaSalva = new Bicicleta(1L, "Caloi", "Ceci", 1990, "nova");

        // "O Roteiro do Dublê":
        // QUANDO (when) o repository.save() for chamado com QUALQUER (any) objeto Bicicleta...
        // ENTÃO (thenReturn) retorne o nosso objeto "bicicletaSalva"
        when(bicicletaRepository.save(any(Bicicleta.class))).thenReturn(bicicletaSalva);

        // --- 2. Act (Agir / "Quando...") ---

        // Executamos o método que estamos testando
        BicicletaOutputDTO output = bicicletaService.incluirBicicleta(input);

        // --- 3. Assert (Verificar / "Então...") ---

        // Verificamos se o resultado não é nulo
        assertNotNull(output);

        // Verificamos se a Regra R1 (status=nova) foi aplicada
        assertEquals("nova", output.getStatus());

        // Verificamos se o ID foi preenchido
        assertEquals(1L, output.getId());

        // Verificamos se o "Porteiro" FAKE foi chamado exatamente 1 vez
        verify(bicicletaRepository, times(1)).save(any(Bicicleta.class));
    }

    // --- NOVOS TESTES DO CRUD (INCREMENTO) ---

    @Test
    public void deveListarTodasAsBicicletas() {
        // --- 1. Arrange ---
        // Lista "fake" que o banco de dados retornaria
        List<Bicicleta> bicicletasNoBanco = List.of(
                new Bicicleta(1L, "Caloi", "Ceci", 1990, "nova"),
                new Bicicleta(2L, "Monark", "Barra Forte", 1985, "disponivel")
        );
        // "O Roteiro do Dublê": QUANDO o repository.findAll() for chamado... ENTÃO retorne a lista fake.
        when(bicicletaRepository.findAll()).thenReturn(bicicletasNoBanco);

        // --- 2. Act ---
        List<BicicletaOutputDTO> resultado = bicicletaService.listarBicicletas();

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(2, resultado.size()); // Verifica se os 2 itens da lista foram retornados
        assertEquals("Caloi", resultado.get(0).getMarca());
        assertEquals("Monark", resultado.get(1).getMarca());
        verify(bicicletaRepository, times(1)).findAll(); // Verifica se o repository foi chamado
    }

    @Test
    public void deveBuscarBicicletaPorIdComSucesso() {
        // --- 1. Arrange ---
        long idBuscado = 1L;
        Bicicleta bicicletaNoBanco = new Bicicleta(idBuscado, "Caloi", "Ceci", 1990, "nova");

        // "O Roteiro do Dublê": QUANDO o repository.findById(1L) for chamado... ENTÃO retorne a bicicleta fake
        when(bicicletaRepository.findById(idBuscado)).thenReturn(Optional.of(bicicletaNoBanco));

        // --- 2. Act ---
        BicicletaOutputDTO resultado = bicicletaService.buscarBicicletaPorId(idBuscado);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals(idBuscado, resultado.getId());
        assertEquals("Caloi", resultado.getMarca());
        verify(bicicletaRepository, times(1)).findById(idBuscado);
    }

    @Test
    public void deveLancarExcecaoAoBuscarBicicletaIdInexistente() {
        // --- 1. Arrange ---
        long idInexistente = 99L;

        // "O Roteiro do Dublê": QUANDO o repository.findById(99L) for chamado... ENTÃO retorne "vazio"
        when(bicicletaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // --- 2. Act & 3. Assert ---
        // Verificamos se o Service lança a nossa exceção customizada
        BicicletaException excecao = assertThrows(BicicletaException.class, () -> {
            bicicletaService.buscarBicicletaPorId(idInexistente);
        });

        // Verificamos a mensagem de erro
        assertEquals("Bicicleta não encontrada com o ID: " + idInexistente, excecao.getMessage());
        verify(bicicletaRepository, times(1)).findById(idInexistente);
    }

    @Test
    public void deveAlterarBicicletaComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;

        // Dados que o usuário envia
        BicicletaInputDTO input = new BicicletaInputDTO();
        input.setMarca("Caloi_NOVA");
        input.setModelo("Ceci_NOVA");
        input.setAno(2000);

        // Bicicleta como está no banco ANTES de alterar
        Bicicleta bicicletaAntiga = new Bicicleta(idExistente, "Caloi", "Ceci", 1990, "nova");

        // Bicicleta como ela deve ficar DEPOIS de salvar
        Bicicleta bicicletaAtualizada = new Bicicleta(idExistente, "Caloi_NOVA", "Ceci_NOVA", 2000, "nova");

        // "Roteiro":
        // 1. QUANDO o repository.findById(1L) for chamado... ENTÃO retorne a bicicleta antiga
        when(bicicletaRepository.findById(idExistente)).thenReturn(Optional.of(bicicletaAntiga));
        // 2. QUANDO o repository.save() for chamado... ENTÃO retorne a bicicleta atualizada
        when(bicicletaRepository.save(any(Bicicleta.class))).thenReturn(bicicletaAtualizada);

        // --- 2. Act ---
        BicicletaOutputDTO resultado = bicicletaService.alterarBicicleta(idExistente, input);

        // --- 3. Assert ---
        assertNotNull(resultado);
        assertEquals("Caloi_NOVA", resultado.getMarca()); // Verifica se o dado foi alterado
        assertEquals(2000, resultado.getAno()); // Verifica se o dado foi alterado
        assertEquals("nova", resultado.getStatus()); // Verifica se o status NÃO foi alterado (Regra R3)
        verify(bicicletaRepository, times(1)).findById(idExistente);
        verify(bicicletaRepository, times(1)).save(any(Bicicleta.class));
    }

    @Test
    public void deveExcluirBicicletaComSucesso() {
        // --- 1. Arrange ---
        long idExistente = 1L;
        Bicicleta bicicletaNoBanco = new Bicicleta(idExistente, "Caloi", "Ceci", 1990, "nova");

        // "Roteiro":
        // 1. QUANDO o repository.findById(1L) for chamado... ENTÃO retorne a bicicleta (para passar na checagem)
        when(bicicletaRepository.findById(idExistente)).thenReturn(Optional.of(bicicletaNoBanco));
        // 2. QUANDO o repository.deleteById(1L) for chamado... ENTÃO não faça nada (é um método void)
        doNothing().when(bicicletaRepository).deleteById(idExistente);

        // --- 2. Act ---
        // Chamamos o método (que é void)
        bicicletaService.excluirBicicleta(idExistente);

        // --- 3. Assert ---
        // Apenas verificamos se o repository foi chamado para buscar E para deletar
        verify(bicicletaRepository, times(1)).findById(idExistente);
        verify(bicicletaRepository, times(1)).deleteById(idExistente);
    }
}