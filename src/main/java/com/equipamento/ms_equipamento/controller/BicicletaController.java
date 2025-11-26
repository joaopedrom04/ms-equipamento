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

/**
 * Controller (O "Recepcionista" da API)
 * Expõe o endpoint POST /bicicleta e operações de rede.
 */
@RestController
@RequestMapping("/bicicleta")
public class BicicletaController {

    private final BicicletaService bicicletaService;

    // Injeção de Dependência do "Cérebro" (Service)
    public BicicletaController(BicicletaService bicicletaService) {
        this.bicicletaService = bicicletaService;
    }

    /**
     * Endpoint para UC10: Incluir bicicleta.
     * Mapeado para POST /bicicleta
     */
    @PostMapping
    public ResponseEntity<BicicletaOutputDTO> incluirBicicleta(@Valid @RequestBody BicicletaInputDTO input) {
        // @Valid dispara as validações
        BicicletaOutputDTO output = bicicletaService.incluirBicicleta(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    // --- NOVOS ENDPOINTS DO CRUD (INCREMENTO) ---

    /**
     * Endpoint para UC10: Listar bicicletas.
     * Mapeado para GET /bicicleta
     */
    @GetMapping
    public ResponseEntity<List<BicicletaOutputDTO>> listarBicicletas() {
        List<BicicletaOutputDTO> lista = bicicletaService.listarBicicletas();
        return ResponseEntity.ok(lista);
    }

    /**
     * Endpoint para UC10: Obter uma bicicleta.
     * Mapeado para GET /bicicleta/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<BicicletaOutputDTO> buscarBicicletaPorId(@PathVariable Long id) {
        BicicletaOutputDTO output = bicicletaService.buscarBicicletaPorId(id);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC10: Editar bicicleta.
     * Mapeado para PUT /bicicleta/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<BicicletaOutputDTO> alterarBicicleta(@PathVariable Long id, @Valid @RequestBody BicicletaInputDTO input) {
        BicicletaOutputDTO output = bicicletaService.alterarBicicleta(id, input);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC10: Remover bicicleta.
     * Mapeado para DELETE /bicicleta/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirBicicleta(@PathVariable Long id) {
        bicicletaService.excluirBicicleta(id);
        return ResponseEntity.noContent().build();
    }

    // --- NOVOS ENDPOINTS (OPERAÇÕES DE REDE) ---

    /**
     * UC08: Incluir Bicicleta na Rede de Totens
     */
    @PostMapping("/integrarNaRede")
    public ResponseEntity<Void> integrarBicicletaNaRede(@Valid @RequestBody IntegrarBicicletaDTO input) {
        bicicletaService.integrarBicicletaNaRede(input);
        return ResponseEntity.ok().build();
    }

    /**
     * UC09: Retirar Bicicleta da Rede
     */
    @PostMapping("/retirarDaRede")
    public ResponseEntity<Void> retirarBicicletaDaRede(@Valid @RequestBody RetirarBicicletaDTO input) {
        bicicletaService.retirarBicicletaDaRede(input);
        return ResponseEntity.ok().build();
    }

    /**
     * Auxiliar: Alterar Status da Bicicleta
     */
    @PostMapping("/{id}/status/{acao}")
    public ResponseEntity<BicicletaOutputDTO> alterarStatusBicicleta(@PathVariable Long id, @PathVariable String acao) {
        BicicletaOutputDTO output = bicicletaService.alterarStatus(id, acao);
        return ResponseEntity.ok(output);
    }
}