package com.dudazfd.cotacoes.service;

import com.dudazfd.cotacoes.domain.Cotacao;
import com.dudazfd.cotacoes.domain.StatusCotacao;
import com.dudazfd.cotacoes.dto.CotacaoDtos.CotacaoRequest;
import com.dudazfd.cotacoes.dto.CotacaoDtos.CotacaoResponse;
import com.dudazfd.cotacoes.dto.CotacaoDtos.ItemRequest;
import com.dudazfd.cotacoes.exception.RecursoNaoEncontradoException;
import com.dudazfd.cotacoes.repository.CotacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CotacaoService {

    private final CotacaoRepository repository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public CotacaoService(CotacaoRepository repository, ClienteService clienteService,
                          ProdutoService produtoService) {
        this.repository = repository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
    }

    @Transactional(readOnly = true)
    public List<CotacaoResponse> listar(StatusCotacao status) {
        List<Cotacao> cotacoes = status == null
                ? repository.findAllByOrderByCriadaEmDesc()
                : repository.findByStatusOrderByCriadaEmDesc(status);
        return cotacoes.stream().map(CotacaoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CotacaoResponse buscar(Long id) {
        return CotacaoResponse.de(entidade(id));
    }

    @Transactional
    public CotacaoResponse criar(CotacaoRequest req) {
        Cotacao cotacao = new Cotacao(clienteService.entidade(req.clienteId()), req.margemPercentual(),
                req.descontoPercentual(), req.validade());
        for (ItemRequest item : req.itens()) {
            cotacao.adicionarItem(produtoService.entidade(item.produtoId()), item.quantidade());
        }
        cotacao.calcularResumo(); // valida as regras de preço antes de salvar
        return CotacaoResponse.de(repository.save(cotacao));
    }

    @Transactional
    public CotacaoResponse mudarStatus(Long id, StatusCotacao novo) {
        Cotacao cotacao = entidade(id);
        cotacao.mudarStatus(novo);
        return CotacaoResponse.de(cotacao);
    }

    private Cotacao entidade(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cotação", id));
    }
}
