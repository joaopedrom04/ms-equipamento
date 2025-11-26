package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.AcaoTrancaDTO;
import com.equipamento.ms_equipamento.dto.IntegrarTrancaDTO;
import com.equipamento.ms_equipamento.dto.RetirarTrancaDTO;
import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException; // Certifique-se de que sua exception lida com NOT_FOUND e BAD_REQUEST (422)
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.model.Totem;
import com.equipamento.ms_equipamento.model.Tranca;
import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import com.equipamento.ms_equipamento.repository.TotemRepository;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrancaService {

    private final TrancaRepository trancaRepository;
    private final TotemRepository totemRepository;
    private final BicicletaRepository bicicletaRepository; // Nova injeção necessária

    public TrancaService(TrancaRepository trancaRepository,
                         TotemRepository totemRepository,
                         BicicletaRepository bicicletaRepository) {
        this.trancaRepository = trancaRepository;
        this.totemRepository = totemRepository;
        this.bicicletaRepository = bicicletaRepository;
    }

    // --- CRUD BÁSICO ---

    public TrancaOutputDTO incluirTranca(TrancaInputDTO input) {
        Tranca tranca = new Tranca();
        tranca.setModelo(input.getModelo());
        tranca.setAnoDeFabricacao(input.getAnoDeFabricacao());
        tranca.setStatus("NOVA");
        Tranca trancaSalva = trancaRepository.save(tranca);
        return new TrancaOutputDTO(trancaSalva);
    }

    public List<TrancaOutputDTO> listarTrancas() {
        return trancaRepository.findAll().stream().map(TrancaOutputDTO::new).collect(Collectors.toList());
    }

    public TrancaOutputDTO buscarTrancaPorId(Long id) {
        return new TrancaOutputDTO(encontrarTranca(id));
    }

    public TrancaOutputDTO alterarTranca(Long id, TrancaInputDTO input) {
        Tranca tranca = encontrarTranca(id);
        tranca.setModelo(input.getModelo());
        tranca.setAnoDeFabricacao(input.getAnoDeFabricacao());
        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    public void excluirTranca(Long id) {
        Tranca tranca = encontrarTranca(id);
        // Regra R4: Não excluir se tiver bicicleta (implementação simples)
        if(tranca.getBicicleta() != null) {
            // Aqui idealmente seria erro 422, mas vamos lançar Runtime por enquanto
            throw new TrancaException("Não é possível excluir tranca com bicicleta presa.");
        }
        trancaRepository.deleteById(id);
    }

    // --- UC11: INTEGRAR NA REDE ---
    public void integrarTrancaNaRede(IntegrarTrancaDTO input) {
        Tranca tranca = encontrarTranca(input.getIdTranca());
        String status = tranca.getStatus().toUpperCase();
        if (!"NOVA".equals(status) && !"EM_REPARO".equals(status) && !"EM REPARO".equals(status)) {
            throw new TrancaException("Status inválido. Tranca deve ser NOVA ou EM_REPARO.");
        }
        Totem totem = totemRepository.findById(input.getIdTotem())
                .orElseThrow(() -> new TrancaException("Totem não encontrado: " + input.getIdTotem()));

        tranca.setTotem(totem);
        tranca.setStatus("LIVRE");
        trancaRepository.save(tranca);
    }

    // --- UC12: RETIRAR DA REDE (NOVO) ---
    public void retirarTrancaDaRede(RetirarTrancaDTO input) {
        Tranca tranca = encontrarTranca(input.getIdTranca());
        Totem totem = totemRepository.findById(input.getIdTotem())
                .orElseThrow(() -> new TrancaException("Totem não encontrado"));

        // Validação: Tranca deve pertencer ao totem informado
        if (tranca.getTotem() == null || !tranca.getTotem().getId().equals(totem.getId())) {
            throw new TrancaException("A tranca não pertence ao totem informado.");
        }

        // Validação: Tranca deve estar sem bicicleta
        if (tranca.getBicicleta() != null) {
            throw new TrancaException("Não é possível retirar tranca com bicicleta presa.");
        }

        // Lógica: Desvincular e mudar status
        tranca.setTotem(null);
        tranca.setStatus(input.getStatusAcaoReparador()); // "APOSENTADA" ou "EM_REPARO"

        trancaRepository.save(tranca);
        // TODO: Enviar email reparador
    }

    // --- GET BICICLETA NA TRANCA (NOVO) ---
    public Bicicleta getBicicletaNaTranca(Long idTranca) {
        Tranca tranca = encontrarTranca(idTranca);
        if (tranca.getBicicleta() == null) {
            throw new TrancaException("Não há bicicleta nesta tranca."); // Vai virar 404
        }
        return tranca.getBicicleta();
    }

    // --- TRANCAR (Simulação Hardware) (NOVO) ---
    public TrancaOutputDTO trancar(Long idTranca, Long idBicicleta) {
        Tranca tranca = encontrarTranca(idTranca);

        // Regra do Swagger: Se tiver ID da bicicleta, associa e muda status da bike
        if (idBicicleta != null) {
            Bicicleta bike = bicicletaRepository.findById(idBicicleta)
                    .orElseThrow(() -> new TrancaException("Bicicleta não encontrada"));
            tranca.setBicicleta(bike);
            bike.setStatus("DISPONIVEL"); // Bike travada no posto fica disponível para aluguel? Ou EM_USO? Swagger não especifica, assumindo DISPONIVEL
            bicicletaRepository.save(bike);
        }

        tranca.setStatus("OCUPADA");
        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    // --- DESTRANCAR (Simulação Hardware) (NOVO) ---
    public TrancaOutputDTO destrancar(Long idTranca, Long idBicicleta) {
        Tranca tranca = encontrarTranca(idTranca);

        // Regra Swagger: Se tiver ID, desassocia e muda status da bike
        if (idBicicleta != null) {
            // Verifica se a bike informada é a que está presa
            if (tranca.getBicicleta() != null && tranca.getBicicleta().getId().equals(idBicicleta)) {
                Bicicleta bike = tranca.getBicicleta();
                bike.setStatus("EM_USO"); // Bike solta = Em uso pelo ciclista
                bicicletaRepository.save(bike);

                tranca.setBicicleta(null); // Soltou a bike
            }
        }

        tranca.setStatus("LIVRE");
        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    // --- ALTERAR STATUS (AUXILIAR) (NOVO) ---
    public TrancaOutputDTO alterarStatus(Long idTranca, String acao) {
        Tranca tranca = encontrarTranca(idTranca);

        // Swagger define ENUM ['DESTRANCAR', 'TRANCAR'] no path parameter
        if ("TRANCAR".equalsIgnoreCase(acao)) {
            tranca.setStatus("OCUPADA");
        } else if ("DESTRANCAR".equalsIgnoreCase(acao)) {
            tranca.setStatus("LIVRE");
        } else {
            // Caso usem para forçar outros status (flexibilidade)
            tranca.setStatus(acao.toUpperCase());
        }

        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    private Tranca encontrarTranca(Long id) {
        return trancaRepository.findById(id)
                .orElseThrow(() -> new TrancaException("Tranca não encontrada com o ID: " + id));
    }
}