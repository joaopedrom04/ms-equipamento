package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO para o endpoint POST /tranca/integrarNaRede
 * Representa a ação do reparador instalando uma tranca no totem.
 */
@Data
public class IntegrarTrancaDTO {

    @NotNull(message = "ID do Totem é obrigatório")
    private Long idTotem;

    @NotNull(message = "ID da Tranca é obrigatório")
    private Long idTranca;

    @NotNull(message = "ID do Funcionário é obrigatório")
    private Long idFuncionario;
}