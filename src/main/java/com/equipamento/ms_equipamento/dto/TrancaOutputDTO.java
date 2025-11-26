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

    // --- NOVOS CAMPOS DE RELACIONAMENTO ---
    private Long idTotem;     // Para saber em qual totem a tranca está instalada
    private Long idBicicleta; // Para saber qual bicicleta está presa nela (se houver)

    /**
     * Construtor que facilita a conversão de Model (Entidade) para DTO.
     */
    public TrancaOutputDTO(Tranca tranca) {
        this.id = tranca.getId();
        this.modelo = tranca.getModelo();
        this.anoDeFabricacao = tranca.getAnoDeFabricacao();
        this.status = tranca.getStatus();

        // Extração segura do ID do Totem
        // (Pode ser null se a tranca acabou de ser criada ou foi aposentada)
        if (tranca.getTotem() != null) {
            this.idTotem = tranca.getTotem().getId();
        }

        // Extração segura do ID da Bicicleta
        // (Pode ser null se a tranca estiver LIVRE)
        if (tranca.getBicicleta() != null) {
            this.idBicicleta = tranca.getBicicleta().getId();
        }
    }
}