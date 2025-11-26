package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Bicicleta;
import lombok.Data;


@Data
public class BicicletaOutputDTO {

    private Long id;
    private String marca;
    private String modelo;
    private Integer ano;
    private String status;


    public BicicletaOutputDTO(Bicicleta bicicleta) {
        this.id = bicicleta.getId();
        this.marca = bicicleta.getMarca();
        this.modelo = bicicleta.getModelo();
        this.ano = bicicleta.getAno();
        this.status = bicicleta.getStatus();
    }
}