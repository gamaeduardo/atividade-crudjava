package com.fatec.sistemamudancas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fatec.sistemamudancas.entity.OrcamentoEntity;

public interface OrcamentoRepository 
    extends JpaRepository<OrcamentoEntity, Integer> {
}
