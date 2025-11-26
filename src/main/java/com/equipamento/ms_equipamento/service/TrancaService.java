package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.dto.AcaoTrancaDTO;
import com.equipamento.ms_equipamento.dto.IntegrarTrancaDTO;
import com.equipamento.ms_equipamento.dto.RetirarTrancaDTO;
import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.exception.TrancaException;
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
    private final BicicletaRepository bicicletaRepository;

    // --- CONSTANTES PARA EVITAR CODE SMELL NO SONAR ---
    private static final String STATUS_NOVA = "NOVA";
    private static final String STATUS_LIVRE = "LIVRE";
    private static final String STATUS_OCUPADA = "OCUPADA";
    private static final String STATUS_EM_REPARO = "EM_REPARO";
    private static final String STATUS_APOSENTADA = "APOSENTADA";
    private static final String STATUS_DISPONIVEL = "DISPONIVEL"; // Para a bicicleta
    private static final String STATUS_EM_USO = "EM_USO"; // Para a bicicleta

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
        tranca.setStatus(STATUS_NOVA);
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
        if(tranca.getBicicleta() != null) {
            throw new TrancaException("Não é possível excluir tranca com bicicleta presa.");
        }
        trancaRepository.deleteById(id);
    }

    // --- UC11: INTEGRAR NA REDE ---
    public void integrarTrancaNaRede(IntegrarTrancaDTO input) {
        Tranca tranca = encontrarTranca(input.getIdTranca());
        String status = tranca.getStatus().toUpperCase();

        // Validação usando constantes ou string literals dentro do equals (o Sonar aceita se for validação)
        if (!STATUS_NOVA.equals(status) && !STATUS_EM_REPARO.equals(status) && !"EM REPARO".equals(status)) {
            throw new TrancaException("Status inválido. Tranca deve ser NOVA ou EM_REPARO.");
        }
        Totem totem = totemRepository.findById(input.getIdTotem())
                .orElseThrow(() -> new TrancaException("Totem não encontrado: " + input.getIdTotem()));

        tranca.setTotem(totem);
        tranca.setStatus(STATUS_LIVRE); // Uso da constante
        trancaRepository.save(tranca);
    }

    // --- UC12: RETIRAR DA REDE ---
    public void retirarTrancaDaRede(RetirarTrancaDTO input) {
        Tranca tranca = encontrarTranca(input.getIdTranca());
        Totem totem = totemRepository.findById(input.getIdTotem())
                .orElseThrow(() -> new TrancaException("Totem não encontrado"));

        if (tranca.getTotem() == null || !tranca.getTotem().getId().equals(totem.getId())) {
            throw new TrancaException("A tranca não pertence ao totem informado.");
        }

        if (tranca.getBicicleta() != null) {
            throw new TrancaException("Não é possível retirar tranca com bicicleta presa.");
        }

        tranca.setTotem(null);
        tranca.setStatus(input.getStatusAcaoReparador().toUpperCase());

        trancaRepository.save(tranca);
    }

    // --- GET BICICLETA NA TRANCA ---
    public Bicicleta getBicicletaNaTranca(Long idTranca) {
        Tranca tranca = encontrarTranca(idTranca);
        if (tranca.getBicicleta() == null) {
            throw new TrancaException("Não há bicicleta nesta tranca.");
        }
        return tranca.getBicicleta();
    }

    // --- TRANCAR (Simulação Hardware) ---
    public TrancaOutputDTO trancar(Long idTranca, Long idBicicleta) {
        Tranca tranca = encontrarTranca(idTranca);

        if (idBicicleta != null) {
            Bicicleta bike = bicicletaRepository.findById(idBicicleta)
                    .orElseThrow(() -> new TrancaException("Bicicleta não encontrada"));
            tranca.setBicicleta(bike);
            bike.setStatus(STATUS_DISPONIVEL); // Uso da constante
            bicicletaRepository.save(bike);
        }

        tranca.setStatus(STATUS_OCUPADA); // Uso da constante
        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    // --- DESTRANCAR (Simulação Hardware) ---
    public TrancaOutputDTO destrancar(Long idTranca, Long idBicicleta) {
        Tranca tranca = encontrarTranca(idTranca);

        if (idBicicleta != null) {
            if (tranca.getBicicleta() != null && tranca.getBicicleta().getId().equals(idBicicleta)) {
                Bicicleta bike = tranca.getBicicleta();
                bike.setStatus(STATUS_EM_USO); // Uso da constante
                bicicletaRepository.save(bike);

                tranca.setBicicleta(null);
            }
        }

        tranca.setStatus(STATUS_LIVRE); // Uso da constante
        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    // --- ALTERAR STATUS (AUXILIAR) ---
    public TrancaOutputDTO alterarStatus(Long idTranca, String acao) {
        Tranca tranca = encontrarTranca(idTranca);

        if ("TRANCAR".equalsIgnoreCase(acao)) {
            tranca.setStatus(STATUS_OCUPADA);
        } else if ("DESTRANCAR".equalsIgnoreCase(acao)) {
            tranca.setStatus(STATUS_LIVRE);
        } else {
            tranca.setStatus(acao.toUpperCase());
        }

        return new TrancaOutputDTO(trancaRepository.save(tranca));
    }

    private Tranca encontrarTranca(Long id) {
        return trancaRepository.findById(id)
                .orElseThrow(() -> new TrancaException("Tranca não encontrada com o ID: " + id));
    }
}