package com.equipamento.ms_equipamento.repository;

import com.equipamento.ms_equipamento.model.Totem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TotemRepository extends JpaRepository<Totem, Long> {
}