package com.equipamento.ms_equipamento.repository;

import com.equipamento.ms_equipamento.model.Totem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository (O "Porteiro" do Banco)
 * Interface do Spring Data JPA para a entidade Totem.
 * (UC14)
 */
@Repository
public interface TotemRepository extends JpaRepository<Totem, Long> {
    // Métodos CRUD (save, findById, findAll, delete) já vêm de graça
}