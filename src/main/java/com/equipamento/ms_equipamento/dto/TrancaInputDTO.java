package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TrancaInputDTO {

    @NotBlank(message = "Modelo é obrigatório")
    private String modelo;

    @NotNull(message = "Ano de fabricação é obrigatório")
    private Integer anoDeFabricacao;
}