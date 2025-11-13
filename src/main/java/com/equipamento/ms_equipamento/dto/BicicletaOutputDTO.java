package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Bicicleta;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Contrato"
 * Representa os dados que a nossa API vai responder após criar a bicicleta.
 * É seguro enviar este objeto, pois ele não contém dados sensíveis do banco.
 */
@Data
public class BicicletaOutputDTO {

    private Long id;
    private String marca;
    private String modelo;
    private Integer ano;
    private String status;

    /**
     * Construtor que facilita a conversão de Model (Entidade) para DTO.
     * Esta é a "ponte" entre a camada interna e a camada externa.
     * (Não precisa de import de Bicicleta pois está no mesmo package)
     */
    public BicicletaOutputDTO(Bicicleta bicicleta) {
        this.id = bicicleta.getId();
        this.marca = bicicleta.getMarca();
        this.modelo = bicicleta.getModelo();
        this.ano = bicicleta.getAno();
        this.status = bicicleta.getStatus();
    }
}