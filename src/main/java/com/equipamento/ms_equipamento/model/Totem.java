package com.equipamento.ms_equipamento.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa a Entidade Totem (o "molde" da tabela no banco de dados).
 * (UC14)
 */
@Entity
@Table(name = "totens") // Nome da tabela no banco
@Data // Adiciona Getters, Setters, toString, etc. (Lombok)
@NoArgsConstructor // Adiciona construtor vazio (Obrigatório para JPA)
@AllArgsConstructor // Adiciona construtor com todos os campos
public class Totem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // "Número" (Regra R2: gerado pelo sistema)

    @NotBlank(message = "Localização é obrigatória") // Regra R1
    private String localizacao;

    @NotBlank(message = "Descrição é obrigatória") // Regra R1
    private String descricao;

    /**
     * Relacionamento: Um Totem possui VÁRIAS Trancas.
     * mappedBy = "totem": Indica que o "dono" da chave estrangeira é a classe Tranca.
     * cascade = CascadeType.ALL: Se deletar o Totem, deleta as trancas junto (cuidado com isso no futuro, mas ok pro MVP).
     */
    @OneToMany(mappedBy = "totem", cascade = CascadeType.ALL)
    @ToString.Exclude // Evita loop infinito ao imprimir o objeto no console
    private List<Tranca> trancas = new ArrayList<>();
}