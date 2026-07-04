package com.modeloanemico.modeloanemico.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modeloanemico.modeloanemico.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
