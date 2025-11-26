package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.IntegrarBicicletaDTO;
import com.equipamento.ms_equipamento.dto.RetirarBicicletaDTO;
import com.equipamento.ms_equipamento.service.BicicletaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bicicleta")
public class BicicletaController {

    private final BicicletaService bicicletaService;

    public BicicletaController(BicicletaService bicicletaService) {
        this.bicicletaService = bicicletaService;
    }

    @PostMapping
    public ResponseEntity<BicicletaOutputDTO> incluirBicicleta(@Valid @RequestBody BicicletaInputDTO input) {
        BicicletaOutputDTO output = bicicletaService.incluirBicicleta(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    @GetMapping
    public ResponseEntity<List<BicicletaOutputDTO>> listarBicicletas() {
        List<BicicletaOutputDTO> lista = bicicletaService.listarBicicletas();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BicicletaOutputDTO> buscarBicicletaPorId(@PathVariable Long id) {
        BicicletaOutputDTO output = bicicletaService.buscarBicicletaPorId(id);
        return ResponseEntity.ok(output);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BicicletaOutputDTO> alterarBicicleta(@PathVariable Long id, @Valid @RequestBody BicicletaInputDTO input) {
        BicicletaOutputDTO output = bicicletaService.alterarBicicleta(id, input);
        return ResponseEntity.ok(output);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirBicicleta(@PathVariable Long id) {
        bicicletaService.excluirBicicleta(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/integrarNaRede")
    public ResponseEntity<Void> integrarBicicletaNaRede(@Valid @RequestBody IntegrarBicicletaDTO input) {
        bicicletaService.integrarBicicletaNaRede(input);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/retirarDaRede")
    public ResponseEntity<Void> retirarBicicletaDaRede(@Valid @RequestBody RetirarBicicletaDTO input) {
        bicicletaService.retirarBicicletaDaRede(input);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/status/{acao}")
    public ResponseEntity<BicicletaOutputDTO> alterarStatusBicicleta(@PathVariable Long id, @PathVariable String acao) {
        BicicletaOutputDTO output = bicicletaService.alterarStatus(id, acao);
        return ResponseEntity.ok(output);
    }
}