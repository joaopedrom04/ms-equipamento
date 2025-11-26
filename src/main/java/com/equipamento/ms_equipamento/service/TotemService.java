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

@Service
public class TotemService {

    private final TotemRepository totemRepository;

    public TotemService(TotemRepository totemRepository) {
        this.totemRepository = totemRepository;
    }

    public TotemOutputDTO incluirTotem(TotemInputDTO input) {
        Totem totem = new Totem();
        totem.setLocalizacao(input.getLocalizacao());
        totem.setDescricao(input.getDescricao());
        Totem totemSalvo = totemRepository.save(totem);
        return new TotemOutputDTO(totemSalvo);
    }

    public List<TotemOutputDTO> listarTotens() {
        return totemRepository.findAll()
                .stream()
                .map(TotemOutputDTO::new)
                .toList();
    }

    public TotemOutputDTO buscarTotemPorId(Long id) {
        Totem totem = encontrarTotem(id);
        return new TotemOutputDTO(totem);
    }

    public TotemOutputDTO alterarTotem(Long id, TotemInputDTO input) {
        Totem totem = encontrarTotem(id);
        totem.setLocalizacao(input.getLocalizacao());
        totem.setDescricao(input.getDescricao());
        Totem totemSalvo = totemRepository.save(totem);
        return new TotemOutputDTO(totemSalvo);
    }

    public void excluirTotem(Long id) {
        Totem totem = encontrarTotem(id);

        if (!totem.getTrancas().isEmpty()) {
            throw new TotemException("Não é possível excluir totem que possui trancas associadas.");
        }

        totemRepository.deleteById(id);
    }

    public List<TrancaOutputDTO> listarTrancasDoTotem(Long idTotem) {
        Totem totem = encontrarTotem(idTotem);
        return totem.getTrancas()
                .stream()
                .map(TrancaOutputDTO::new)
                .toList();
    }

    public List<BicicletaOutputDTO> listarBicicletasDoTotem(Long idTotem) {
        Totem totem = encontrarTotem(idTotem);
        return totem.getTrancas()
                .stream()
                .filter(tranca -> tranca.getBicicleta() != null)
                .map(Tranca::getBicicleta)
                .map(BicicletaOutputDTO::new)
                .toList();
    }

    private Totem encontrarTotem(Long id) {
        return totemRepository.findById(id)
                .orElseThrow(() -> new TotemException("Totem não encontrado com o ID: " + id));
    }
}