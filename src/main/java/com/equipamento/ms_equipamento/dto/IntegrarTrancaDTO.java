package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class IntegrarTrancaDTO {

    @NotNull(message = "ID do Totem é obrigatório")
    private Long idTotem;

    @NotNull(message = "ID da Tranca é obrigatório")
    private Long idTranca;

    @NotNull(message = "ID do Funcionário é obrigatório")
    private Long idFuncionario;
}