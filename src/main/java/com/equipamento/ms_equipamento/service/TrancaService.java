package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service (O "Cérebro" da Aplicação)
 * Toda a lógica de negócio do UC13 (Manter Tranca) mora aqui.
 */
@Service
public class TrancaService {

    private final TrancaRepository trancaRepository;

    // Injeção de Dependência via Construtor
    public TrancaService(TrancaRepository trancaRepository) {
        this.trancaRepository = trancaRepository;
    }

    /**
     * Implementa a lógica principal do UC13 (Incluir Tranca).
     * @param input O DTO vindo do Controller
     * @return O DTO de resposta
     */
    public TrancaOutputDTO incluirTranca(TrancaInputDTO input) {
        // 1. Converter o "Formulário" (DTO) para a "Entidade" (Model)
        Tranca tranca = new Tranca();
        tranca.setModelo(input.getModelo());
        tranca.setAnoDeFabricacao(input.getAnoDeFabricacao());

        // 2. Aplicar a Regra de Negócio R1
        tranca.setStatus("nova");

        // 3. Chamar o "Porteiro" (Repository) para salvar no banco
        Tranca trancaSalva = trancaRepository.save(tranca);

        // 4. Converter a Entidade salva para o DTO de Resposta e retornar
        return new TrancaOutputDTO(trancaSalva);
    }

    /**
     * Lista todas as trancas cadastradas.
     * (Implementa GET /tranca)
     */
    public List<TrancaOutputDTO> listarTrancas() {
        return trancaRepository.findAll()
                .stream()
                .map(TrancaOutputDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Busca uma tranca específica pelo ID.
     * (Implementa GET /tranca/{id})
     */
    public TrancaOutputDTO buscarTrancaPorId(Long id) {
        Tranca tranca = encontrarTranca(id); // Usa nosso atalho
        return new TrancaOutputDTO(tranca);
    }

    /**
     * Altera os dados de uma tranca existente.
     * (Implementa PUT /tranca/{id})
     * (Regra R3 do UC13: Não permite alterar status ou ID)
     */
    public TrancaOutputDTO alterarTranca(Long id, TrancaInputDTO input) {
        // 1. Encontra a tranca no banco (ou lança 404)
        Tranca tranca = encontrarTranca(id);

        // 2. Atualiza os campos (Regra R2)
        tranca.setModelo(input.getModelo());
        tranca.setAnoDeFabricacao(input.getAnoDeFabricacao());
        // (Não mexemos no Status, como pede a R3)

        // 3. Salva a tranca atualizada
        Tranca trancaSalva = trancaRepository.save(tranca);

        // 4. Retorna o DTO atualizado
        return new TrancaOutputDTO(trancaSalva);
    }

    /**
     * Exclui uma tranca do banco.
     * (Implementa DELETE /tranca/{id})
     * // TODO: Implementar Regra R4 (Não excluir se tiver bicicleta)
     */
    public void excluirTranca(Long id) {
        // 1. Encontra a tranca no banco (ou lança 404)
        encontrarTranca(id);

        // 2. Manda o Repository excluir
        trancaRepository.deleteById(id);
    }

    /**
     * Método de atalho privado para buscar uma tranca ou lançar erro 404.
     */
    private Tranca encontrarTranca(Long id) {
        return trancaRepository.findById(id)
                .orElseThrow(() -> new TrancaException("Tranca não encontrada com o ID: " + id));
    }
}