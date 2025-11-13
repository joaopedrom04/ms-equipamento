package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Formulário"
 * Representa os dados que o usuário DEVE enviar para criar uma bicicleta.
 * Note que 'id' e 'status' não estão aqui, pois o usuário não pode defini-los (Regras R1 e R5).
 */
@Data
public class BicicletaInputDTO {

    @NotBlank(message = "Marca é obrigatória") // Validação de entrada (Regra R2)
    private String marca;

    @NotBlank(message = "Modelo é obrigatório") // Validação de entrada (Regra R2)
    private String modelo;

    @NotNull(message = "Ano é obrigatório") // Validação de entrada (Regra R2)
    private Integer ano;
}