package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.IntegrarBicicletaDTO;
import com.equipamento.ms_equipamento.dto.RetirarBicicletaDTO;
import com.equipamento.ms_equipamento.exception.BicicletaException;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service (O "Cérebro" da Aplicação)
 * Toda a lógica de negócio do UC10 (Incluir) e UC08/UC09 (Operações de Rede) mora aqui.
 */
@Service
public class BicicletaService {

    private final BicicletaRepository bicicletaRepository;
    private final TrancaRepository trancaRepository; // Injeção necessária para vincular bike à tranca

    // Usamos Injeção de Dependência via Construtor (melhor prática)
    public BicicletaService(BicicletaRepository bicicletaRepository, TrancaRepository trancaRepository) {
        this.bicicletaRepository = bicicletaRepository;
        this.trancaRepository = trancaRepository;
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

        // 2. Aplicar a Regra de Negócio R1 (Swagger pede maiúsculo geralmente, mantendo padrão NOVA)
        bicicleta.setStatus("NOVA");

        // 3. Chamar o "Porteiro" (Repository) para salvar no banco
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);

        // 4. Converter a Entidade salva para o DTO de Resposta e retornar
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    // --- MÉTODOS DO CRUD (INCREMENTO) ---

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
        // Obs: Idealmente verificar se não está presa em tranca antes de deletar.
        bicicletaRepository.deleteById(id);
    }

    // --- NOVOS MÉTODOS (UC08, UC09 e Status) ---

    /**
     * UC08 - Incluir Bicicleta na Rede de Totens
     * Reparador coloca a bicicleta na tranca.
     */
    public void integrarBicicletaNaRede(IntegrarBicicletaDTO input) {
        // 1. Buscar Bicicleta
        Bicicleta bicicleta = encontrarBicicleta(input.getIdBicicleta());

        // 2. Validar Status da Bicicleta (Deve ser NOVA ou EM_REPARO)
        String statusBike = bicicleta.getStatus().toUpperCase();
        if (!"NOVA".equals(statusBike) && !"EM_REPARO".equals(statusBike) && !"EM REPARO".equals(statusBike)) {
            throw new BicicletaException("Status da bicicleta inválido para integração. Deve ser NOVA ou EM_REPARO.");
        }

        // 3. Buscar Tranca
        Tranca tranca = trancaRepository.findById(input.getIdTranca())
                .orElseThrow(() -> new BicicletaException("Tranca não encontrada com ID: " + input.getIdTranca()));

        // 4. Validar se Tranca está LIVRE (Status LIVRE e sem bicicleta presa)
        if (tranca.getBicicleta() != null || !"LIVRE".equalsIgnoreCase(tranca.getStatus())) {
            throw new BicicletaException("A Tranca informada não está livre para receber bicicleta.");
        }

        // 5. VINCULAR (A mágica acontece aqui)
        tranca.setBicicleta(bicicleta); // Prende a bike na tranca
        tranca.setStatus("OCUPADA");    // Tranca fica ocupada

        bicicleta.setStatus("DISPONIVEL"); // Bike fica disponível para aluguel

        // 6. Salvar (Salvando ambos para garantir consistência)
        bicicletaRepository.save(bicicleta);
        trancaRepository.save(tranca);

        // TODO: Enviar email para funcionário via microsserviço Externo
        System.out.println("Email enviado para funcionário " + input.getIdFuncionario());
    }

    /**
     * UC09 - Retirar Bicicleta do Sistema de Totens para Reparo
     * Reparador retira a bicicleta da tranca.
     */
    public void retirarBicicletaDaRede(RetirarBicicletaDTO input) {
        // 1. Buscar Tranca
        Tranca tranca = trancaRepository.findById(input.getIdTranca())
                .orElseThrow(() -> new BicicletaException("Tranca não encontrada com ID: " + input.getIdTranca()));

        // 2. Buscar Bicicleta
        Bicicleta bicicleta = encontrarBicicleta(input.getIdBicicleta());

        // 3. Validar se a bicicleta está REALMENTE nessa tranca
        if (tranca.getBicicleta() == null || !tranca.getBicicleta().getId().equals(bicicleta.getId())) {
            throw new BicicletaException("A bicicleta informada não está presa na tranca informada.");
        }

        // 4. DESVINCULAR
        String acao = input.getStatusAcaoReparador().toUpperCase(); // APOSENTADA ou EM_REPARO

        tranca.setBicicleta(null); // Solta a bike
        tranca.setStatus("LIVRE"); // Tranca fica livre

        bicicleta.setStatus(acao); // Atualiza status da bike (ex: EM_REPARO)

        // 5. Salvar
        bicicletaRepository.save(bicicleta);
        trancaRepository.save(tranca);

        // TODO: Enviar email
        System.out.println("Email de retirada enviado para funcionário " + input.getIdFuncionario());
    }

    /**
     * Método auxiliar para alterar status manualmente (Ex: Aposentar direto)
     */
    public BicicletaOutputDTO alterarStatus(Long id, String acao) {
        Bicicleta bicicleta = encontrarBicicleta(id);
        // Converte a ação (ex: APOSENTADA) para maiúsculo e seta
        bicicleta.setStatus(acao.toUpperCase());
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);
        return new BicicletaOutputDTO(bicicletaSalva);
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