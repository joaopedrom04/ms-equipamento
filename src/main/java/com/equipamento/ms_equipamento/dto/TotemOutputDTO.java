package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Totem;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Contrato"
 * Representa os dados que a nossa API vai responder.
 * (UC14)
 */
@Data
public class TotemOutputDTO {

    private Long id;
    private String localizacao;
    private String descricao;

    /**
     * Construtor que facilita a conversão de Model (Entidade) para DTO.
     */
    public TotemOutputDTO(Totem totem) {
        this.id = totem.getId();
        this.localizacao = totem.getLocalizacao();
        this.descricao = totem.getDescricao();
    }
}