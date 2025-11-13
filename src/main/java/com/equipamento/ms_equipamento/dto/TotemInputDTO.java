package com.equipamento.ms_equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Formulário"
 * Representa os dados que o usuário DEVE enviar para criar um totem.
 * (UC14)
 */
@Data
public class TotemInputDTO {

    @NotBlank(message = "Localização é obrigatória") // Validação de entrada (Regra R1)
    private String localizacao;

    @NotBlank(message = "Descrição é obrigatória") // Validação de entrada (Regra R1)
    private String descricao;
}