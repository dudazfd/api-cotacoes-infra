package com.dudazfd.cotacoes.repository;

import com.dudazfd.cotacoes.domain.Categoria;
import com.dudazfd.cotacoes.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByAtivoTrueOrderByNome();

    List<Produto> findByAtivoTrueAndCategoriaOrderByNome(Categoria categoria);

    boolean existsBySku(String sku);
}
