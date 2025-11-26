package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TotemException;
import com.equipamento.ms_equipamento.model.Totem;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.TotemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service (O "Cérebro" da Aplicação)
 * Toda a lógica de negócio do UC14 (Manter Totem) mora aqui.
 */
@Service
public class TotemService {

    private final TotemRepository totemRepository;

    // Injeção de Dependência via Construtor
    public TotemService(TotemRepository totemRepository) {
        this.totemRepository = totemRepository;
    }

    /**
     * Implementa a lógica principal do UC14 (Incluir Totem).
     * @param input O DTO vindo do Controller
     * @return O DTO de resposta
     */
    public TotemOutputDTO incluirTotem(TotemInputDTO input) {
        // 1. Converter o "Formulário" (DTO) para a "Entidade" (Model)
        Totem totem = new Totem();
        totem.setLocalizacao(input.getLocalizacao());
        totem.setDescricao(input.getDescricao());

        // 2. Chamar o "Porteiro" (Repository) para salvar no banco
        Totem totemSalvo = totemRepository.save(totem);

        // 3. Converter a Entidade salva para o DTO de Resposta e retornar
        return new TotemOutputDTO(totemSalvo);
    }

    /**
     * Lista todos os totens cadastrados.
     * (Implementa GET /totem)
     */
    public List<TotemOutputDTO> listarTotens() {
        return totemRepository.findAll()
                .stream()
                .map(TotemOutputDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Busca um totem específico pelo ID.
     * (Implementa GET /totem/{id})
     */
    public TotemOutputDTO buscarTotemPorId(Long id) {
        Totem totem = encontrarTotem(id); // Usa nosso atalho
        return new TotemOutputDTO(totem);
    }

    /**
     * Altera os dados de um totem existente.
     * (Implementa PUT /totem/{id})
     */
    public TotemOutputDTO alterarTotem(Long id, TotemInputDTO input) {
        // 1. Encontra o totem no banco (ou lança 404)
        Totem totem = encontrarTotem(id);

        // 2. Atualiza os campos (Regra R1)
        totem.setLocalizacao(input.getLocalizacao());
        totem.setDescricao(input.getDescricao());

        // 3. Salva o totem atualizado
        Totem totemSalvo = totemRepository.save(totem);

        // 4. Retorna o DTO atualizado
        return new TotemOutputDTO(totemSalvo);
    }

    /**
     * Exclui um totem do banco.
     * (Implementa DELETE /totem/{id})
     */
    public void excluirTotem(Long id) {
        // 1. Encontra o totem no banco (ou lança 404)
        Totem totem = encontrarTotem(id);


        if (!totem.getTrancas().isEmpty()) {
            // Idealmente lançar erro 422, mas Runtime serve por enquanto
            throw new TotemException("Não é possível excluir totem que possui trancas associadas.");
        }

        // 2. Manda o Repository excluir
        totemRepository.deleteById(id);
    }

    // --- MÉTODOS NOVOS (LISTAGENS DO TOTEM) ---

    /**
     * Lista todas as trancas pertencentes a um totem.
     * Endpoint auxiliar para UC14.
     */
    public List<TrancaOutputDTO> listarTrancasDoTotem(Long idTotem) {
        Totem totem = encontrarTotem(idTotem);
        // Aproveita o relacionamento @OneToMany já carregado pelo Hibernate
        return totem.getTrancas()
                .stream()
                .map(TrancaOutputDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Lista todas as bicicletas presas nas trancas deste totem.
     * Endpoint auxiliar para UC14.
     */
    public List<BicicletaOutputDTO> listarBicicletasDoTotem(Long idTotem) {
        Totem totem = encontrarTotem(idTotem);
        // Navega: Totem -> Lista de Trancas -> Bicicleta (se existir)
        return totem.getTrancas()
                .stream()
                .filter(tranca -> tranca.getBicicleta() != null) // Filtra só as trancas ocupadas
                .map(Tranca::getBicicleta) // Extrai a bicicleta da tranca
                .map(BicicletaOutputDTO::new) // Converte para DTO
                .collect(Collectors.toList());
    }

    /**
     * Método de atalho privado para buscar um totem ou lançar erro 404.
     */
    private Totem encontrarTotem(Long id) {
        return totemRepository.findById(id)
                .orElseThrow(() -> new TotemException("Totem não encontrado com o ID: " + id));
    }
}