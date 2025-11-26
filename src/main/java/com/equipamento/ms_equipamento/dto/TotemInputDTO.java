package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TotemInputDTO {

    @NotBlank(message = "Localização é obrigatória")
    private String localizacao;

    @NotBlank(message = "Descrição é obrigatória")
    private String descricao;
}