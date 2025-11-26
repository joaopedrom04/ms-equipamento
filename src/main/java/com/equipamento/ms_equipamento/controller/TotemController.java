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

@RestController
@RequestMapping("/totem")
public class TotemController {

    private final TotemService totemService;

    public TotemController(TotemService totemService) {
        this.totemService = totemService;
    }

    @PostMapping
    public ResponseEntity<TotemOutputDTO> incluirTotem(@Valid @RequestBody TotemInputDTO input) {
        TotemOutputDTO output = totemService.incluirTotem(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    @GetMapping
    public ResponseEntity<List<TotemOutputDTO>> listarTotens() {
        List<TotemOutputDTO> lista = totemService.listarTotens();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TotemOutputDTO> buscarTotemPorId(@PathVariable Long id) {
        TotemOutputDTO output = totemService.buscarTotemPorId(id);
        return ResponseEntity.ok(output);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TotemOutputDTO> alterarTotem(@PathVariable Long id, @Valid @RequestBody TotemInputDTO input) {
        TotemOutputDTO output = totemService.alterarTotem(id, input);
        return ResponseEntity.ok(output);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTotem(@PathVariable Long id) {
        totemService.excluirTotem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/trancas")
    public ResponseEntity<List<TrancaOutputDTO>> listarTrancasDoTotem(@PathVariable Long id) {
        List<TrancaOutputDTO> lista = totemService.listarTrancasDoTotem(id);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}/bicicletas")
    public ResponseEntity<List<BicicletaOutputDTO>> listarBicicletasDoTotem(@PathVariable Long id) {
        List<BicicletaOutputDTO> lista = totemService.listarBicicletasDoTotem(id);
        return ResponseEntity.ok(lista);
    }
}