package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaInputDTO;
import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.service.BicicletaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller (O "Recepcionista" da API)
 * Expõe o endpoint POST /bicicleta.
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
        // A anotação @Valid aqui dispara as validações que colocamos no DTO (Regra R2)
        // Se a validação falhar, o Spring nem chama este método (retorna 400 Bad Request)

        // 1. Passa o trabalho para o "Cérebro" (Service)
        BicicletaOutputDTO output = bicicletaService.incluirBicicleta(input);

        // 2. Retorna o DTO de resposta com o Status 201 (Created)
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
        // Retorna 204 No Content (padrão para DELETE com sucesso)
        return ResponseEntity.noContent().build();
    }
}