package com.modeloanemico.modeloanemico.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modeloanemico.modeloanemico.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
