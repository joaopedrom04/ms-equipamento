package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Totem;
import lombok.Data;


@Data
public class TotemOutputDTO {

    private Long id;
    private String localizacao;
    private String descricao;


    public TotemOutputDTO(Totem totem) {
        this.id = totem.getId();
        this.localizacao = totem.getLocalizacao();
        this.descricao = totem.getDescricao();
    }
}