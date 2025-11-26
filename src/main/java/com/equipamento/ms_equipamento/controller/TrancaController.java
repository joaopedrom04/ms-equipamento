package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.*;
import com.equipamento.ms_equipamento.model.Bicicleta;
import com.equipamento.ms_equipamento.service.TrancaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tranca")
public class TrancaController {

    private final TrancaService trancaService;

    public TrancaController(TrancaService trancaService) {
        this.trancaService = trancaService;
    }

    // --- CRUD ---
    @PostMapping
    public ResponseEntity<TrancaOutputDTO> incluirTranca(@Valid @RequestBody TrancaInputDTO input) {
        TrancaOutputDTO output = trancaService.incluirTranca(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    @GetMapping
    public ResponseEntity<List<TrancaOutputDTO>> listarTrancas() {
        return ResponseEntity.ok(trancaService.listarTrancas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrancaOutputDTO> buscarTrancaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(trancaService.buscarTrancaPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrancaOutputDTO> alterarTranca(@PathVariable Long id, @Valid @RequestBody TrancaInputDTO input) {
        return ResponseEntity.ok(trancaService.alterarTranca(id, input));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTranca(@PathVariable Long id) {
        trancaService.excluirTranca(id);
        return ResponseEntity.noContent().build();
    }

    // --- AÇÕES OPERACIONAIS (NOVOS) ---

    @PostMapping("/integrarNaRede")
    public ResponseEntity<Void> integrarTrancaNaRede(@Valid @RequestBody IntegrarTrancaDTO input) {
        trancaService.integrarTrancaNaRede(input);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/retirarDaRede")
    public ResponseEntity<Void> retirarTrancaDaRede(@Valid @RequestBody RetirarTrancaDTO input) {
        trancaService.retirarTrancaDaRede(input);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/bicicleta")
    public ResponseEntity<Bicicleta> buscarBicicletaNaTranca(@PathVariable Long id) {
        Bicicleta bicicleta = trancaService.getBicicletaNaTranca(id);
        return ResponseEntity.ok(bicicleta);
    }

    @PostMapping("/{id}/trancar")
    public ResponseEntity<TrancaOutputDTO> trancar(@PathVariable Long id, @RequestBody(required = false) AcaoTrancaDTO input) {
        // O input pode ser nulo ou ter bicicleta nula, o service trata
        Long idBicicleta = (input != null) ? input.getBicicleta() : null;
        return ResponseEntity.ok(trancaService.trancar(id, idBicicleta));
    }

    @PostMapping("/{id}/destrancar")
    public ResponseEntity<TrancaOutputDTO> destrancar(@PathVariable Long id, @RequestBody(required = false) AcaoTrancaDTO input) {
        Long idBicicleta = (input != null) ? input.getBicicleta() : null;
        return ResponseEntity.ok(trancaService.destrancar(id, idBicicleta));
    }

    @PostMapping("/{id}/status/{acao}")
    public ResponseEntity<TrancaOutputDTO> alterarStatus(@PathVariable Long id, @PathVariable String acao) {
        return ResponseEntity.ok(trancaService.alterarStatus(id, acao));
    }
}