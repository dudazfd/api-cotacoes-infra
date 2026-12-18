package com.dudazfd.cotacoes.service;

import com.dudazfd.cotacoes.domain.Categoria;
import com.dudazfd.cotacoes.domain.Produto;
import com.dudazfd.cotacoes.dto.ProdutoDtos.ProdutoRequest;
import com.dudazfd.cotacoes.dto.ProdutoDtos.ProdutoResponse;
import com.dudazfd.cotacoes.exception.RecursoNaoEncontradoException;
import com.dudazfd.cotacoes.exception.RegraNegocioException;
import com.dudazfd.cotacoes.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(Categoria categoria) {
        List<Produto> produtos = categoria == null
                ? repository.findByAtivoTrueOrderByNome()
                : repository.findByAtivoTrueAndCategoriaOrderByNome(categoria);
        return produtos.stream().map(ProdutoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return ProdutoResponse.de(entidade(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest req) {
        String sku = req.sku().trim().toUpperCase();
        if (repository.existsBySku(sku)) {
            throw new RegraNegocioException("Já existe um produto com o SKU " + sku);
        }
        Produto produto = new Produto(sku, req.nome(), req.fabricante(), req.categoria(), req.precoCusto());
        return ProdutoResponse.de(repository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest req) {
        Produto produto = entidade(id);
        produto.atualizar(req.nome(), req.fabricante(), req.categoria(), req.precoCusto());
        return ProdutoResponse.de(produto);
    }

    /** Exclusão lógica: o produto pode estar em cotações antigas. */
    @Transactional
    public void desativar(Long id) {
        entidade(id).desativar();
    }

    Produto entidade(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }
}
