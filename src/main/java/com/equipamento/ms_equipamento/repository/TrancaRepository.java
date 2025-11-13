package com.equipamento.ms_equipamento.repository;

import com.equipamento.ms_equipamento.model.Tranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository (O "Porteiro" do Banco)
 * Interface do Spring Data JPA para a entidade Tranca.
 * (UC13)
 */
@Repository
public interface TrancaRepository extends JpaRepository<Tranca, Long> {
    // Métodos CRUD (save, findById, findAll, delete) já vêm de graça
}