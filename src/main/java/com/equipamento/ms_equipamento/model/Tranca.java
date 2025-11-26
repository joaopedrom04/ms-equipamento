package com.equipamento.ms_equipamento.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa a Entidade Tranca (o "molde" da tabela no banco de dados).
 * (UC13)
 */
@Entity
@Table(name = "trancas") // Nome da tabela no banco
@Data // Adiciona Getters, Setters, toString, etc. (Lombok)
@NoArgsConstructor // Adiciona construtor vazio (Obrigatório para JPA)
@AllArgsConstructor // Adiciona construtor com todos os campos
public class Tranca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // "Número" (Regra R3: gerado pelo sistema, não pode editar)

    @NotBlank(message = "Modelo é obrigatório") // Regra R2
    private String modelo;

    @NotNull(message = "Ano de fabricação é obrigatório") // Regra R2
    private Integer anoDeFabricacao;

    @NotBlank
    private String status; // Regra R1: Será definido como "nova" pelo Service

    /**
     * Relacionamento: Muitas Trancas pertencem a UM Totem.
     * Cria a coluna "totem_id" no banco de dados.
     */
    @ManyToOne
    @JoinColumn(name = "totem_id")
    private Totem totem;

    /**
     * Relacionamento: Uma Tranca pode ter UMA Bicicleta presa nela.
     * Cria a coluna "bicicleta_id" no banco de dados.
     * Pode ser null (se a tranca estiver vazia).
     */
    @OneToOne
    @JoinColumn(name = "bicicleta_id")
    private Bicicleta bicicleta;
}