package com.fatec.sistemamudancas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fatec.sistemamudancas.entity.ClienteEntity;

public interface ClienteRepository 
    extends JpaRepository<ClienteEntity, Integer> {
}
