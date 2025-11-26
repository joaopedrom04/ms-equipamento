package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.dto.BicicletaOutputDTO;
import com.equipamento.ms_equipamento.dto.TotemInputDTO;
import com.equipamento.ms_equipamento.dto.TotemOutputDTO;
import com.equipamento.ms_equipamento.dto.TrancaOutputDTO;
import com.equipamento.ms_equipamento.service.TotemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller (O "Recepcionista" da API)
 * Expõe os endpoints do CRUD /totem (UC14).
 */
@RestController
@RequestMapping("/totem")
public class TotemController {

    private final TotemService totemService;

    // Injeção de Dependência do "Cérebro" (Service)
    public TotemController(TotemService totemService) {
        this.totemService = totemService;
    }

    /**
     * Endpoint para UC14: Incluir totem.
     * Mapeado para POST /totem
     */
    @PostMapping
    public ResponseEntity<TotemOutputDTO> incluirTotem(@Valid @RequestBody TotemInputDTO input) {
        // @Valid dispara as validações (@NotBlank) do DTO (Regra R1)
        TotemOutputDTO output = totemService.incluirTotem(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    /**
     * Endpoint para UC14: Listar totens.
     * Mapeado para GET /totem
     */
    @GetMapping
    public ResponseEntity<List<TotemOutputDTO>> listarTotens() {
        List<TotemOutputDTO> lista = totemService.listarTotens();
        return ResponseEntity.ok(lista);
    }

    /**
     * Endpoint para UC14: Obter um totem.
     * Mapeado para GET /totem/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TotemOutputDTO> buscarTotemPorId(@PathVariable Long id) {
        TotemOutputDTO output = totemService.buscarTotemPorId(id);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC14: Editar totem.
     * Mapeado para PUT /totem/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TotemOutputDTO> alterarTotem(@PathVariable Long id, @Valid @RequestBody TotemInputDTO input) {
        TotemOutputDTO output = totemService.alterarTotem(id, input);
        return ResponseEntity.ok(output);
    }

    /**
     * Endpoint para UC14: Remover totem.
     * Mapeado para DELETE /totem/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTotem(@PathVariable Long id) {
        totemService.excluirTotem(id);
        return ResponseEntity.noContent().build(); // Retorna 204 No Content
    }

    // --- NOVOS ENDPOINTS (LISTAGEM DE ITENS DO TOTEM) ---

    /**
     * Endpoint auxiliar UC14: Listar trancas de um totem.
     * Mapeado para GET /totem/{id}/trancas
     */
    @GetMapping("/{id}/trancas")
    public ResponseEntity<List<TrancaOutputDTO>> listarTrancasDoTotem(@PathVariable Long id) {
        List<TrancaOutputDTO> lista = totemService.listarTrancasDoTotem(id);
        return ResponseEntity.ok(lista);
    }

    /**
     * Endpoint auxiliar UC14: Listar bicicletas de um totem.
     * Mapeado para GET /totem/{id}/bicicletas
     */
    @GetMapping("/{id}/bicicletas")
    public ResponseEntity<List<BicicletaOutputDTO>> listarBicicletasDoTotem(@PathVariable Long id) {
        List<BicicletaOutputDTO> lista = totemService.listarBicicletasDoTotem(id);
        return ResponseEntity.ok(lista);
    }
}