package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.exception.BicicletaException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service (O "Cérebro" da Aplicação)
 * Toda a lógica de negócio do UC10 (Incluir) mora aqui.
 */
@Service
public class BicicletaService {

    private final BicicletaRepository bicicletaRepository;

    // Usamos Injeção de Dependência via Construtor (melhor prática)
    public BicicletaService(BicicletaRepository bicicletaRepository) {
        this.bicicletaRepository = bicicletaRepository;
    }

    /**
     * Implementa a lógica principal do UC10 (Incluir).
     * @param input O DTO vindo do Controller
     * @return O DTO de resposta
     */
    public BicicletaOutputDTO incluirBicicleta(BicicletaInputDTO input) {
        // 1. Converter o "Formulário" (DTO) para a "Entidade" (Model)
        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setMarca(input.getMarca());
        bicicleta.setModelo(input.getModelo());
        bicicleta.setAno(input.getAno());

        // 2. Aplicar a Regra de Negócio R1
        bicicleta.setStatus("nova");

        // 3. Chamar o "Porteiro" (Repository) para salvar no banco
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);

        // 4. Converter a Entidade salva para o DTO de Resposta e retornar
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    // --- NOVOS MÉTODOS DO CRUD (INCREMENTO) ---

    /**
     * Lista todas as bicicletas cadastradas.
     * (Implementa GET /bicicleta)
     */
    public List<BicicletaOutputDTO> listarBicicletas() {
        return bicicletaRepository.findAll() // 1. Busca todos os Models
                .stream()                      // 2. Converte para Stream
                .map(BicicletaOutputDTO::new)  // 3. Converte cada Model para DTO
                .collect(Collectors.toList()); // 4. Retorna a lista de DTOs
    }

    /**
     * Busca uma bicicleta específica pelo ID.
     * (Implementa GET /bicicleta/{id})
     */
    public BicicletaOutputDTO buscarBicicletaPorId(Long id) {
        Bicicleta bicicleta = encontrarBicicleta(id); // Usa nosso atalho
        return new BicicletaOutputDTO(bicicleta);
    }

    /**
     * Altera os dados de uma bicicleta existente.
     * (Implementa PUT /bicicleta/{id})
     * (Regra R3 do UC10: Não permite alterar status ou ID, só marca, modelo e ano)
     */
    public BicicletaOutputDTO alterarBicicleta(Long id, BicicletaInputDTO input) {
        // 1. Encontra a bicicleta no banco (ou lança 404)
        Bicicleta bicicleta = encontrarBicicleta(id);

        // 2. Atualiza os campos permitidos
        bicicleta.setMarca(input.getMarca());
        bicicleta.setModelo(input.getModelo());
        bicicleta.setAno(input.getAno());
        // (Não mexemos no Status, como pede a R3)

        // 3. Salva a bicicleta atualizada
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);

        // 4. Retorna o DTO atualizado
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    /**
     * Exclui uma bicicleta do banco.
     * (Implementa DELETE /bicicleta/{id})
     * (Para as regras R4 e A2.3, vamos usar a exclusão física por enquanto.
     * Mudar o status para "excluída" (soft delete) é uma melhoria futura.)
     */
    public void excluirBicicleta(Long id) {
        // 1. Encontra a bicicleta no banco (ou lança 404)
        encontrarBicicleta(id);

        // 2. Manda o Repository excluir
        bicicletaRepository.deleteById(id);
    }

    /**
     * Método de atalho privado para buscar uma bicicleta ou lançar erro 404.
     * Evita repetição de código (DRY - Don't Repeat Yourself).
     */
    private Bicicleta encontrarBicicleta(Long id) {
        return bicicletaRepository.findById(id)
                .orElseThrow(() -> new BicicletaException("Bicicleta não encontrada com o ID: " + id));
    }
}