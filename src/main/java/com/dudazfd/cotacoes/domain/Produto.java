package com.dudazfd.cotacoes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 60)
    private String fabricante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    @Column(name = "preco_custo", nullable = false, precision = 15, scale = 2)
    private BigDecimal precoCusto;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Produto() {
    }

    public Produto(String sku, String nome, String fabricante, Categoria categoria, BigDecimal precoCusto) {
        this.sku = sku;
        this.nome = nome;
        this.fabricante = fabricante;
        this.categoria = categoria;
        this.precoCusto = precoCusto;
    }

    public void atualizar(String nome, String fabricante, Categoria categoria, BigDecimal precoCusto) {
        this.nome = nome;
        this.fabricante = fabricante;
        this.categoria = categoria;
        this.precoCusto = precoCusto;
    }

    public void desativar() {
        this.ativo = false;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getNome() { return nome; }
    public String getFabricante() { return fabricante; }
    public Categoria getCategoria() { return categoria; }
    public BigDecimal getPrecoCusto() { return precoCusto; }
    public boolean isAtivo() { return ativo; }
}
