package com.equipamento.ms_equipamento.controller;

import com.equipamento.ms_equipamento.service.DadosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DadosController {

    private final DadosService dadosService;

    public DadosController(DadosService dadosService) {
        this.dadosService = dadosService;
    }

    @GetMapping("/restaurarBanco")
    public ResponseEntity<Void> restaurarBanco() {
        dadosService.restaurarBanco();
        return ResponseEntity.ok().build();
    }
}