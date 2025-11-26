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

@Service
public class BicicletaService {

    private static final String STATUS_NOVA = "NOVA";
    private static final String STATUS_LIVRE = "LIVRE";
    private static final String STATUS_OCUPADA = "OCUPADA";
    private static final String STATUS_EM_REPARO = "EM_REPARO";
    private static final String STATUS_DISPONIVEL = "DISPONIVEL";

    private final BicicletaRepository bicicletaRepository;
    private final TrancaRepository trancaRepository;

    public BicicletaService(BicicletaRepository bicicletaRepository, TrancaRepository trancaRepository) {
        this.bicicletaRepository = bicicletaRepository;
        this.trancaRepository = trancaRepository;
    }

    public BicicletaOutputDTO incluirBicicleta(BicicletaInputDTO input) {
        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setMarca(input.getMarca());
        bicicleta.setModelo(input.getModelo());
        bicicleta.setAno(input.getAno());
        bicicleta.setStatus(STATUS_NOVA);
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    public List<BicicletaOutputDTO> listarBicicletas() {
        return bicicletaRepository.findAll()
                .stream()
                .map(BicicletaOutputDTO::new)
                .toList();
    }

    public BicicletaOutputDTO buscarBicicletaPorId(Long id) {
        Bicicleta bicicleta = encontrarBicicleta(id);
        return new BicicletaOutputDTO(bicicleta);
    }

    public BicicletaOutputDTO alterarBicicleta(Long id, BicicletaInputDTO input) {
        Bicicleta bicicleta = encontrarBicicleta(id);
        bicicleta.setMarca(input.getMarca());
        bicicleta.setModelo(input.getModelo());
        bicicleta.setAno(input.getAno());
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    public void excluirBicicleta(Long id) {
        encontrarBicicleta(id);
        bicicletaRepository.deleteById(id);
    }

    public void integrarBicicletaNaRede(IntegrarBicicletaDTO input) {
        Bicicleta bicicleta = encontrarBicicleta(input.getIdBicicleta());

        String statusBike = bicicleta.getStatus().toUpperCase();
        if (!STATUS_NOVA.equals(statusBike) && !STATUS_EM_REPARO.equals(statusBike) && !"EM REPARO".equals(statusBike)) {
            throw new BicicletaException("Status da bicicleta inválido para integração. Deve ser NOVA ou EM_REPARO.");
        }

        Tranca tranca = trancaRepository.findById(input.getIdTranca())
                .orElseThrow(() -> new BicicletaException("Tranca não encontrada com ID: " + input.getIdTranca()));

        if (tranca.getBicicleta() != null || !STATUS_LIVRE.equalsIgnoreCase(tranca.getStatus())) {
            throw new BicicletaException("A Tranca informada não está livre para receber bicicleta.");
        }

        tranca.setBicicleta(bicicleta);
        tranca.setStatus(STATUS_OCUPADA);

        bicicleta.setStatus(STATUS_DISPONIVEL);

        bicicletaRepository.save(bicicleta);
        trancaRepository.save(tranca);
    }

    public void retirarBicicletaDaRede(RetirarBicicletaDTO input) {
        Tranca tranca = trancaRepository.findById(input.getIdTranca())
                .orElseThrow(() -> new BicicletaException("Tranca não encontrada com ID: " + input.getIdTranca()));

        Bicicleta bicicleta = encontrarBicicleta(input.getIdBicicleta());

        if (tranca.getBicicleta() == null || !tranca.getBicicleta().getId().equals(bicicleta.getId())) {
            throw new BicicletaException("A bicicleta informada não está presa na tranca informada.");
        }

        String acao = input.getStatusAcaoReparador().toUpperCase();

        tranca.setBicicleta(null);
        tranca.setStatus(STATUS_LIVRE);

        bicicleta.setStatus(acao);

        bicicletaRepository.save(bicicleta);
        trancaRepository.save(tranca);
    }

    public BicicletaOutputDTO alterarStatus(Long id, String acao) {
        Bicicleta bicicleta = encontrarBicicleta(id);
        bicicleta.setStatus(acao.toUpperCase());
        Bicicleta bicicletaSalva = bicicletaRepository.save(bicicleta);
        return new BicicletaOutputDTO(bicicletaSalva);
    }

    private Bicicleta encontrarBicicleta(Long id) {
        return bicicletaRepository.findById(id)
                .orElseThrow(() -> new BicicletaException("Bicicleta não encontrada com o ID: " + id));
    }
}