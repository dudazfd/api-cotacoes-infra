package com.dudazfd.cotacoes.service;

import com.dudazfd.cotacoes.domain.Cliente;
import com.dudazfd.cotacoes.domain.Cnpj;
import com.dudazfd.cotacoes.dto.ClienteDtos.ClienteRequest;
import com.dudazfd.cotacoes.dto.ClienteDtos.ClienteResponse;
import com.dudazfd.cotacoes.exception.RecursoNaoEncontradoException;
import com.dudazfd.cotacoes.exception.RegraNegocioException;
import com.dudazfd.cotacoes.repository.ClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll(Sort.by("razaoSocial")).stream().map(ClienteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(entidade(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest req) {
        if (!Cnpj.valido(req.cnpj())) {
            throw new RegraNegocioException("CNPJ inválido: " + req.cnpj());
        }
        if (repository.existsByCnpj(Cnpj.somenteDigitos(req.cnpj()))) {
            throw new RegraNegocioException("Já existe um cliente com o CNPJ " + Cnpj.formatar(req.cnpj()));
        }
        return ClienteResponse.de(repository.save(new Cliente(req.razaoSocial(), req.cnpj(), req.email())));
    }

    Cliente entidade(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
