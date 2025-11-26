package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Tranca;
import lombok.Data;

@Data
public class TrancaOutputDTO {

    private Long id;
    private String modelo;
    private Integer anoDeFabricacao;
    private String status;
    private Long idTotem;
    private Long idBicicleta;

    public TrancaOutputDTO(Tranca tranca) {
        this.id = tranca.getId();
        this.modelo = tranca.getModelo();
        this.anoDeFabricacao = tranca.getAnoDeFabricacao();
        this.status = tranca.getStatus();

        if (tranca.getTotem() != null) {
            this.idTotem = tranca.getTotem().getId();
        }

        if (tranca.getBicicleta() != null) {
            this.idBicicleta = tranca.getBicicleta().getId();
        }
    }
}