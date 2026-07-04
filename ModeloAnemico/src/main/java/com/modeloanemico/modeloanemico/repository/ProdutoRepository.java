package com.modeloanemico.modeloanemico.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.modeloanemico.modeloanemico.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
