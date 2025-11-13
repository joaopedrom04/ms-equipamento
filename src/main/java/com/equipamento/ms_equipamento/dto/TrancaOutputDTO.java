package com.equipamento.ms_equipamento.dto;

import com.equipamento.ms_equipamento.model.Tranca;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - "Contrato"
 * Representa os dados que a nossa API vai responder.
 * (UC13)
 */
@Data
public class TrancaOutputDTO {

    private Long id;
    private String modelo;
    private Integer anoDeFabricacao;
    private String status;

    /**
     * Construtor que facilita a conversão de Model (Entidade) para DTO.
     */
    public TrancaOutputDTO(Tranca tranca) {
        this.id = tranca.getId();
        this.modelo = tranca.getModelo();
        this.anoDeFabricacao = tranca.getAnoDeFabricacao();
        this.status = tranca.getStatus();
    }
}