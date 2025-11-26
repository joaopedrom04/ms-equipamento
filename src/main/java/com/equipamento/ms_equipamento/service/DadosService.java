package com.equipamento.ms_equipamento.service;

import com.equipamento.ms_equipamento.repository.BicicletaRepository;
import com.equipamento.ms_equipamento.repository.TotemRepository;
import com.equipamento.ms_equipamento.repository.TrancaRepository;
import org.springframework.stereotype.Service;

@Service
public class DadosService {

    private final BicicletaRepository bicicletaRepository;
    private final TotemRepository totemRepository;
    private final TrancaRepository trancaRepository;

    public DadosService(BicicletaRepository bicicletaRepository,
                        TotemRepository totemRepository,
                        TrancaRepository trancaRepository) {
        this.bicicletaRepository = bicicletaRepository;
        this.totemRepository = totemRepository;
        this.trancaRepository = trancaRepository;
    }

    public void restaurarBanco() {
        // 1. Apaga as Trancas primeiro (pois elas referenciam os Totens)
        trancaRepository.deleteAll();

        // 2. Apaga os Totens (agora que estão "livres")
        totemRepository.deleteAll();

        // 3. Apaga as Bicicletas
        bicicletaRepository.deleteAll();
    }
}