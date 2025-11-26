package com.equipamento.ms_equipamento.repository;

import com.equipamento.ms_equipamento.model.Tranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrancaRepository extends JpaRepository<Tranca, Long> {
}