package com.dudazfd.cotacoes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item_cotacao")
public class ItemCotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cotacao_id")
    private Cotacao cotacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    /**
     * Custo do produto no momento da cotação. Se o preço do catálogo mudar
     * depois, a cotação já enviada ao cliente não muda.
     */
    @Column(name = "custo_unitario", nullable = false, precision = 15, scale = 2)
    private BigDecimal custoUnitario;

    protected ItemCotacao() {
    }

    ItemCotacao(Cotacao cotacao, Produto produto, int quantidade) {
        this.cotacao = cotacao;
        this.produto = produto;
        this.quantidade = quantidade;
        this.custoUnitario = produto.getPrecoCusto();
    }

    public CalculadoraCotacao.Linha comoLinha() {
        return new CalculadoraCotacao.Linha(custoUnitario, quantidade);
    }

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getCustoUnitario() { return custoUnitario; }
}
