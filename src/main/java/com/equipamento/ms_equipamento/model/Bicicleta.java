package com.equipamento.ms_equipamento.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa a Entidade Bicicleta (o "molde" da tabela no banco de dados).
 * Esta classe é usada APENAS internamente (Service e Repository).
 * Ela NUNCA deve ser enviada ou recebida pela API.
 */
@Entity
@Table(name = "bicicletas")
@Data // Adiciona Getters, Setters, toString, etc. (Lombok)
@NoArgsConstructor // Adiciona construtor vazio (Obrigatório para JPA)
@AllArgsConstructor // Adiciona construtor com todos os campos
public class Bicicleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // "Número da bicicleta" (Regra R5: gerado pelo sistema)

    @NotBlank(message = "Marca é obrigatória") // Regra R2
    private String marca;

    @NotBlank(message = "Modelo é obrigatório") // Regra R2
    private String modelo;

    @NotNull(message = "Ano é obrigatório") // Regra R2
    private Integer ano;

    @NotBlank
    private String status; // Regra R1: Será definido como "nova" pelo Service
}