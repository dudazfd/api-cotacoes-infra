package com.dudazfd.cotacoes.repository;

import com.dudazfd.cotacoes.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCnpj(String cnpj);
}
