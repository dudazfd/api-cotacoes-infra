package com.dudazfd.cotacoes.repository;

import com.dudazfd.cotacoes.domain.Cotacao;
import com.dudazfd.cotacoes.domain.StatusCotacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotacaoRepository extends JpaRepository<Cotacao, Long> {

    List<Cotacao> findAllByOrderByCriadaEmDesc();

    List<Cotacao> findByStatusOrderByCriadaEmDesc(StatusCotacao status);
}
