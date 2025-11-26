package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class RetirarBicicletaDTO {
    @NotNull
    private Long idTranca;
    @NotNull
    private Long idBicicleta;
    @NotNull
    private Long idFuncionario;
    @NotNull
    private String statusAcaoReparador;
}