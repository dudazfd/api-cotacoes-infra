package com.dudazfd.cotacoes.domain;

import com.dudazfd.cotacoes.exception.RegraNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "cotacao")
public class Cotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCotacao status = StatusCotacao.RASCUNHO;

    @Column(name = "margem_percentual", nullable = false, precision = 5, scale = 2)
    private BigDecimal margemPercentual;

    @Column(name = "desconto_percentual", nullable = false, precision = 5, scale = 2)
    private BigDecimal descontoPercentual;

    @Column(nullable = false)
    private LocalDate validade;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    @OneToMany(mappedBy = "cotacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemCotacao> itens = new ArrayList<>();

    protected Cotacao() {
    }

    public Cotacao(Cliente cliente, BigDecimal margemPercentual, BigDecimal descontoPercentual,
                   LocalDate validade) {
        this.cliente = cliente;
        this.margemPercentual = margemPercentual;
        this.descontoPercentual = descontoPercentual;
        this.validade = validade;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (status != StatusCotacao.RASCUNHO) {
            throw new RegraNegocioException("Só é possível alterar itens de cotações em RASCUNHO");
        }
        if (!produto.isAtivo()) {
            throw new RegraNegocioException("O produto " + produto.getSku() + " está inativo");
        }
        itens.add(new ItemCotacao(this, produto, quantidade));
    }

    public CalculadoraCotacao.Resumo calcularResumo() {
        List<CalculadoraCotacao.Linha> linhas = itens.stream().map(ItemCotacao::comoLinha).toList();
        return CalculadoraCotacao.calcular(linhas, margemPercentual, descontoPercentual);
    }

    public void mudarStatus(StatusCotacao novo) {
        if (!status.podeMudarPara(novo)) {
            throw new RegraNegocioException(
                    "Não é possível mudar a cotação de " + status + " para " + novo
                            + ". Permitidos: " + status.proximosPermitidos());
        }
        if (novo == StatusCotacao.APROVADA && validade.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A cotação venceu em " + validade + " e não pode ser aprovada");
        }
        this.status = novo;
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public StatusCotacao getStatus() { return status; }
    public BigDecimal getMargemPercentual() { return margemPercentual; }
    public BigDecimal getDescontoPercentual() { return descontoPercentual; }
    public LocalDate getValidade() { return validade; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public List<ItemCotacao> getItens() { return Collections.unmodifiableList(itens); }
}
