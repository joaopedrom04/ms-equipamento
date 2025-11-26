package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class IntegrarBicicletaDTO {
    @NotNull
    private Long idTranca;
    @NotNull
    private Long idBicicleta;
    @NotNull
    private Long idFuncionario;
}