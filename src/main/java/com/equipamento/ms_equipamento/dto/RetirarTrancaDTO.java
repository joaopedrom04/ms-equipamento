package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RetirarTrancaDTO {
    @NotNull
    private Long idTotem;
    @NotNull
    private Long idTranca;
    @NotNull
    private Long idFuncionario;
    @NotNull
    private String statusAcaoReparador; // "APOSENTADA" ou "EM_REPARO"
}