package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.TrancaInputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.service.TrancaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller (O "Recepcionista" da API)
 * Expõe os endpoints do CRUD /tranca (UC13).
 */
@RestController
@RequestMapping("/tranca")
public class TrancaController {

    private final TrancaService trancaService;

    // Injeção de Dependência do "Cérebro" (Service)
    public TrancaController(TrancaService trancaService) {
        this.trancaService = trancaService;
    }

    /**
     * Endpoint para UC13: Incluir tranca.
     * Mapeado para POST /tranca
     */
    @PostMapping
    public ResponseEntity<TrancaOutputDTO> incluirTranca(@Valid @RequestBody TrancaInputDTO input) {
        // @Valid dispara as validações (@NotBlank) do DTO (Regra R2)
        TrancaOutputDTO output = trancaService.incluirTranca(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    /**
     * Endpoint para UC13: Listar trancas.
     * Mapeado para GET /tranca
     */
    @GetMapping
    public ResponseEntity<List<TrancaOutputDTO>> listarTrancas() {
        List<TrancaOutputDTO> lista = trancaService.listarTrancas();
        return ResponseEntity.ok(lista);
    }

    /**
     * Endpoint para UC13: Obter uma tranca.
     * Mapeado para GET /tranca/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TrancaOutputDTO> buscarTrancaPorId(@PathVariable Long id) {
        TrancaOutputDTO output = trancaService.buscarTrancaPorId(id);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC13: Editar tranca.
     * Mapeado para PUT /tranca/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TrancaOutputDTO> alterarTranca(@PathVariable Long id, @Valid @RequestBody TrancaInputDTO input) {
        TrancaOutputDTO output = trancaService.alterarTranca(id, input);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC13: Remover tranca.
     * Mapeado para DELETE /tranca/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTranca(@PathVariable Long id) {
        trancaService.excluirTranca(id);
        return ResponseEntity.noContent().build(); // Retorna 204 No Content
    }
}