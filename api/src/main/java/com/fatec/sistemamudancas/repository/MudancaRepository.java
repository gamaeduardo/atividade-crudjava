package com.fatec.sistemamudancas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fatec.sistemamudancas.entity.MudancaEntity;

public interface MudancaRepository 
    extends JpaRepository<MudancaEntity, Integer> {
}
