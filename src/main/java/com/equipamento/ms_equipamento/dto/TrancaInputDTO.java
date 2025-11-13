package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Formulário"
 * Representa os dados que o usuário DEVE enviar para criar uma tranca.
 * (UC13)
 */
@Data
public class TrancaInputDTO {

    @NotBlank(message = "Modelo é obrigatório") // Validação de entrada (Regra R2)
    private String modelo;

    @NotNull(message = "Ano de fabricação é obrigatório") // Validação de entrada (Regra R2)
    private Integer anoDeFabricacao;
}